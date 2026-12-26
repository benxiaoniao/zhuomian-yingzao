// 用法：node 先用后定义.js <文件.jsh>…
// 基石的函数/类定义从上往下生效（不提升），而 jishi 源码静态检查 不查这个。
// 这里找：模块级语句（缩进 0 起头的语句，含括号续行）引用了「同文件里更后面才在模块级定义」的名字。
// 函数体/类体里的引用不算（调用时才解析）。
const fs = require('fs');
const KW = new Set(['函数', '类', '继承', '令', '导入', '从', '为', '如果', '否则', '当', '遍历', '在', '返回', '尝试', '捕获',
  '真', '假', '空', '自身', '且', '或', '非', '与', '全局', '抛出', '打印', '新建', '是实例', '类型', '长度', '文本', '整数', '字符', '范围']);
function stripStrings(line) {
  // 去掉 "…"（\" 不算结束）和 # 注释
  let out = '', inS = false;
  for (let i = 0; i < line.length; i++) {
    const c = line[i];
    if (inS) {
      if (c === String.fromCharCode(92)) { i++; continue; }
      if (c === '"') inS = false;
      continue;
    }
    if (c === '"') { inS = true; continue; }
    if (c === '#') break;
    out += c;
  }
  return out;
}
let total = 0;
for (const f of process.argv.slice(2)) {
  const lines = fs.readFileSync(f, 'utf8').split(/\r?\n/);
  const defLine = new Map();          // 名字 → 模块级定义行
  lines.forEach((raw, i) => {
    const m = raw.match(/^(?:函数|类)\s+([^\s(:（]+)/) || raw.match(/^令\s+([^\s=]+)\s*=/);
    if (m && !defLine.has(m[1])) defLine.set(m[1], i + 1);
  });
  const hits = [];
  let depth = 0, stmtTop = false;     // depth：括号深度；stmtTop：当前多行语句是不是从缩进 0 起头
  lines.forEach((raw, i) => {
    if (/^(?:函数|类)\s/.test(raw)) { depth = 0; stmtTop = false; return; }   // 定义行本身不算（参数名会撞）
    const code = stripStrings(raw);
    const isTop = depth > 0 ? stmtTop : /^[^\s]/.test(raw);
    const show = [];
    let prev = '';
    for (const m of code.matchAll(/(^|[^\.\w\u4e00-\u9fff])([A-Za-z_\u4e00-\u9fff][\w\u4e00-\u9fff]*)/g)) {
      const n = m[2];
      if (KW.has(prev) && (prev === '函数' || prev === '类' || prev === '令' || prev === '为' || prev === '继承')) { prev = n; continue; }
      if (isTop && defLine.has(n) && defLine.get(n) > i + 1) show.push(n + '（定义在 ' + defLine.get(n) + ' 行）');
      prev = n;
    }
    if (show.length) hits.push((i + 1) + ': ' + show.join('、') + '   ← ' + raw.trim().slice(0, 70));
    for (const c of code) { if (c === '(' || c === '[' || c === '{') depth++; else if (c === ')' || c === ']' || c === '}') depth = Math.max(0, depth - 1); }
    if (depth > 0 && /^[^\s]/.test(raw)) stmtTop = true;
    if (depth === 0) stmtTop = false;
  });
  total += hits.length;
  if (hits.length) { console.log('■ ' + f); for (const h of hits) console.log('   ' + h); }
  else console.log('√ ' + f);
}
process.exit(total ? 1 : 0);
