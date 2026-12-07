// Sistema Central do Oscar App — servidor REST/JSON sem dependências externas.
// Requer Node.js 22.13+ (usa node:sqlite). Execute: node server.js
'use strict';
const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');
const { DatabaseSync } = require('node:sqlite');

const PORT = Number(process.env.PORT) || 3000;
const REMOTO = process.env.CATALOGO_URL || 'http://200.236.3.97';
const DATA_DIR = path.join(__dirname, 'data');

// ---------------------------------------------------------------- banco
const db = new DatabaseSync(path.join(__dirname, 'oscar.db'));
db.exec(`
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS usuario (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  login       TEXT    NOT NULL UNIQUE,
  nome        TEXT    NOT NULL,
  senha_hash  TEXT    NOT NULL,
  senha_salt  TEXT    NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_usuario_login ON usuario(login);

-- Uma sessão ativa por usuário; o token é único entre as sessões ativas.
CREATE TABLE IF NOT EXISTS sessao (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  usuario_id  INTEGER NOT NULL UNIQUE REFERENCES usuario(id) ON DELETE CASCADE,
  token       INTEGER NOT NULL UNIQUE CHECK (token BETWEEN 0 AND 100),
  criado_em   TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_sessao_token ON sessao(token);

CREATE TABLE IF NOT EXISTS filme (
  id      TEXT PRIMARY KEY,
  nome    TEXT NOT NULL,
  genero  TEXT NOT NULL,
  foto    TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS diretor (
  id    TEXT PRIMARY KEY,
  nome  TEXT NOT NULL
);

-- UNIQUE(usuario_id) garante 1 voto por usuário.
CREATE TABLE IF NOT EXISTS voto (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  usuario_id  INTEGER NOT NULL UNIQUE REFERENCES usuario(id),
  filme_id    TEXT    NOT NULL REFERENCES filme(id),
  diretor_id  TEXT    NOT NULL REFERENCES diretor(id),
  token       INTEGER NOT NULL,
  criado_em   TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
`);

function hashSenha(senha, salt = crypto.randomBytes(16).toString('hex')) {
  return { salt, hash: crypto.scryptSync(senha, salt, 64).toString('hex') };
}
function senhaConfere(senha, salt, hash) {
  const calc = Buffer.from(hashSenha(senha, salt).hash, 'hex');
  const ref = Buffer.from(hash, 'hex');
  return calc.length === ref.length && crypto.timingSafeEqual(calc, ref);
}

// ------------------------------------------------------------- catálogo
const upFilme = db.prepare(`INSERT INTO filme(id,nome,genero,foto) VALUES(?,?,?,?)
  ON CONFLICT(id) DO UPDATE SET nome=excluded.nome, genero=excluded.genero, foto=excluded.foto`);
const upDiretor = db.prepare(`INSERT INTO diretor(id,nome) VALUES(?,?)
  ON CONFLICT(id) DO UPDATE SET nome=excluded.nome`);

async function lerLista(nomeArquivo) {
  try {
    const r = await fetch(`${REMOTO}/${nomeArquivo}`, { signal: AbortSignal.timeout(4000) });
    if (r.ok) { const j = await r.json(); if (Array.isArray(j)) return j; }
  } catch { /* servidor da Academia fora do ar: usa cópia local */ }
  return JSON.parse(fs.readFileSync(path.join(DATA_DIR, nomeArquivo), 'utf8'));
}

async function sincronizarCatalogo() {
  const [filmes, diretores] = await Promise.all([lerLista('filme.json'), lerLista('diretor.json')]);
  for (const f of filmes) if (f && f.id != null && f.nome) upFilme.run(String(f.id), f.nome, f.genero || '', f.foto || '');
  for (const d of diretores) if (d && d.id != null && d.nome) upDiretor.run(String(d.id), d.nome);
}

// ----------------------------------------------------------------- seed
function seed() {
  const n = db.prepare('SELECT COUNT(*) AS n FROM usuario').get().n;
  if (n > 0) return;
  const usuarios = [
    ['ana', 'Ana Souza', 'ana123'],
    ['bruno', 'Bruno Lima', 'bruno123'],
    ['carla', 'Carla Mendes', 'carla123'],   // já votou
    ['diego', 'Diego Alves', 'diego123'],    // nunca usado
    ['elisa', 'Elisa Rocha', 'elisa123'],    // nunca usado
  ];
  const ins = db.prepare('INSERT INTO usuario(login,nome,senha_hash,senha_salt) VALUES(?,?,?,?)');
  for (const [login, nome, senha] of usuarios) {
    const { hash, salt } = hashSenha(senha);
    ins.run(login, nome, hash, salt);
  }
  const carla = db.prepare('SELECT id FROM usuario WHERE login=?').get('carla').id;
  const f = db.prepare('SELECT id FROM filme ORDER BY id LIMIT 1').get();
  const d = db.prepare('SELECT id FROM diretor ORDER BY id LIMIT 1').get();
  if (f && d) db.prepare('INSERT INTO voto(usuario_id,filme_id,diretor_id,token) VALUES(?,?,?,?)').run(carla, f.id, d.id, 42);
  console.log('Usuários de teste criados.');
}

// ---------------------------------------------------------------- token
function gerarToken(usuarioId) {
  const usados = new Set(db.prepare('SELECT token FROM sessao WHERE usuario_id <> ?').all(usuarioId).map(r => r.token));
  const livres = [];
  for (let t = 0; t <= 100; t++) if (!usados.has(t)) livres.push(t);
  if (livres.length === 0) throw new Error('Sem tokens disponíveis');
  const token = livres[crypto.randomInt(livres.length)];
  db.prepare('DELETE FROM sessao WHERE usuario_id = ?').run(usuarioId);
  db.prepare('INSERT INTO sessao(usuario_id, token) VALUES(?,?)').run(usuarioId, token);
  return token;
}

function votoDoUsuario(usuarioId) {
  const v = db.prepare(`SELECT f.id AS fid, f.nome AS fnome, f.genero, f.foto, d.id AS did, d.nome AS dnome
    FROM voto v JOIN filme f ON f.id=v.filme_id JOIN diretor d ON d.id=v.diretor_id WHERE v.usuario_id=?`).get(usuarioId);
  if (!v) return null;
  return { filme: { id: v.fid, nome: v.fnome, genero: v.genero, foto: v.foto }, diretor: { id: v.did, nome: v.dnome } };
}

// --------------------------------------------------------------- rotas
const texto = (v, max) => typeof v === 'string' && v.trim().length > 0 && v.length <= max;

async function login(body) {
  if (!texto(body.login, 50) || !texto(body.senha, 100))
    return [400, { erro: 'Informe login e senha.' }];
  const u = db.prepare('SELECT * FROM usuario WHERE login = ?').get(body.login.trim());
  if (!u || !senhaConfere(body.senha, u.senha_salt, u.senha_hash))
    return [401, { erro: 'Login ou senha incorretos.' }];
  const token = gerarToken(u.id);
  return [200, { usuario: { login: u.login, nome: u.nome }, token, voto: votoDoUsuario(u.id) }];
}

async function votar(body) {
  const token = Number(body.token);
  if (!texto(body.login, 50) || !Number.isInteger(token) || token < 0 || token > 100 ||
      body.filmeId == null || body.diretorId == null || String(body.filmeId) === '' || String(body.diretorId) === '')
    return [400, { erro: 'Dados do voto incompletos ou inválidos.' }];

  const s = db.prepare(`SELECT s.usuario_id FROM sessao s JOIN usuario u ON u.id=s.usuario_id
    WHERE s.token=? AND u.login=?`).get(token, body.login.trim());
  if (!s) return [401, { erro: 'Token inválido.' }];
  if (db.prepare('SELECT 1 FROM voto WHERE usuario_id=?').get(s.usuario_id))
    return [409, { erro: 'Este usuário já votou.' }];

  const filmeId = String(body.filmeId), diretorId = String(body.diretorId);
  const existe = () => db.prepare('SELECT 1 FROM filme WHERE id=?').get(filmeId) &&
                       db.prepare('SELECT 1 FROM diretor WHERE id=?').get(diretorId);
  if (!existe()) { await sincronizarCatalogo(); }  // lista pode ter mudado
  if (!existe()) return [400, { erro: 'Filme ou diretor inexistente.' }];

  try {
    db.prepare('INSERT INTO voto(usuario_id,filme_id,diretor_id,token) VALUES(?,?,?,?)').run(s.usuario_id, filmeId, diretorId, token);
  } catch (e) {
    if (String(e.message).includes('UNIQUE')) return [409, { erro: 'Este usuário já votou.' }];
    throw e;
  }
  return [201, { mensagem: 'Voto registrado com sucesso!', voto: votoDoUsuario(s.usuario_id) }];
}

// Serviço de Token separado: reautentica e gera um novo token para o usuário.
async function novoToken(body) {
  const [status, r] = await login(body);
  return status === 200 ? [200, { token: r.token }] : [status, r];
}

const rotas = {
  'POST /api/login': login,
  'POST /api/token': novoToken,
  'POST /api/votos': votar,
};

// --------------------------------------------------------------- http
function enviar(res, status, obj) {
  const corpo = JSON.stringify(obj);
  res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8', 'Content-Length': Buffer.byteLength(corpo) });
  res.end(corpo);
}

function lerCorpo(req) {
  return new Promise((ok, falha) => {
    let dados = '';
    req.setEncoding('utf8');
    req.on('data', c => { dados += c; if (dados.length > 10_000) { falha(new Error('grande')); req.destroy(); } });
    req.on('end', () => ok(dados));
    req.on('error', falha);
  });
}

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, 'http://x');
  console.log(new Date().toISOString(), req.method, url.pathname);
  try {
    if (req.method === 'GET' && (url.pathname === '/filme.json' || url.pathname === '/diretor.json')) {
      const arq = url.pathname.slice(1);
      return enviar(res, 200, JSON.parse(fs.readFileSync(path.join(DATA_DIR, arq), 'utf8')));
    }
    const h = rotas[`${req.method} ${url.pathname}`];
    if (!h) return enviar(res, 404, { erro: 'Rota não encontrada.' });
    let body;
    try { body = JSON.parse((await lerCorpo(req)) || '{}'); } catch { return enviar(res, 400, { erro: 'JSON inválido.' }); }
    if (!body || typeof body !== 'object') return enviar(res, 400, { erro: 'JSON inválido.' });
    const [status, obj] = await h(body);
    enviar(res, status, obj);
  } catch (e) {
    console.error(e);
    enviar(res, 500, { erro: 'Erro interno do servidor.' });
  }
});

(async () => {
  await sincronizarCatalogo();
  seed();
  server.listen(PORT, () => console.log(`Sistema Central ouvindo em http://localhost:${PORT}`));
})();
