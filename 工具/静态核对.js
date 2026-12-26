// 用法：node 静态核对.js <静态.json> <包目录> <包内前缀…>
// 静态检查是单文件分析：包目录里跨文件的名字都会报 name.undefined。这里分三类：
//   ① 非 name.undefined 的条目            → 一律列出（真问题）
//   ② 包目录以外文件的 name.undefined      → 一律列出（真问题：tests / 示例 都是单文件）
//   ③ 包目录里、但全包都找不到定义的名字   → 列出（真拼错）；其余算跨文件噪声
const fs = require('fs'), path = require('path');
const [jsonPath, pkgDir] = process.argv.slice(2);
const BS = String.fromCharCode(92);
const j = JSON.parse(fs.readFileSync(jsonPath, 'utf8'));
const norm = p => String(p || '').split(BS).join('/');
const defined = new Set();
for (const f of fs.readdirSync(pkgDir).filter(x => x.endsWith('.jsh'))) {
  const t = fs.readFileSync(path.join(pkgDir, f), 'utf8');
  for (const m of t.matchAll(/(?:^|\n)[ \t]*(?:函数|类)\s+([^\s(:（]+)/g)) defined.add(m[1]);
  for (const m of t.matchAll(/(?:^|\n)[ \t]*令\s+([^\s=]+)\s*=/g)) defined.add(m[1]);
}
const bad = [], noise = new Set();
for (const i of (j.issues || [])) {
  const f = norm(i.file);
  const inPkg = f.startsWith(norm(pkgDir) + '/');
  if ((i.code || '') !== 'name.undefined') { bad.push('① ' + JSON.stringify(i).slice(0, 260)); continue; }
  if (!inPkg) { bad.push('② ' + f + ':' + i.line + ' 名字「' + i.name + '」没定义'); continue; }
  if (defined.has(i.name)) noise.add(i.name);
  else bad.push('③ ' + f + ':' + i.line + ' 包里找不到定义：' + i.name);
}
console.log('条数 ', (j.issues || []).length, '｜跨文件名字（噪声）', noise.size, '种｜真问题', bad.length);
for (const b of bad) console.log('  ', b);
process.exit(bad.length ? 1 : 0);
