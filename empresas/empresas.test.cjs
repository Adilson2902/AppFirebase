const { test } = require("node:test");
const assert = require("node:assert/strict");
const { run, spec, csv, select } = require("./empresas.js");

test("cenário inicial e exportação do recorte", () => {
  const data=run();
  assert.equal(Object.keys(data.metrics).length,6);
  assert.ok(data.rows.some(row=>typeof row[spec.measure]==="number"));
  const original=structuredClone(data.rows);
  const sorted=select(data.rows,"",0,-1);
  assert.deepEqual(data.rows,original);
  assert.equal(sorted.length,original.length);
  assert.ok(csv(data.cols,sorted).startsWith("\uFEFF"));
  assert.match(csv(["A"],[["=teste"]]), /'=teste/);
  assert.deepEqual(select([["Árvore"],["Lago"]],"arvo"),[["Árvore"]]);
  assert.throws(()=>run(""));
});
test("vínculos e ocultação no relatório",()=>{
  const r=run();
  assert.equal(r.metrics["Vínculos errados"],1);
  assert.equal(r.rows[0][5],26);
  assert.doesNotMatch(JSON.stringify(r),/Lua|Teste A|exemplo/);
});
test("raiz alternativa e erros estruturais",()=>{
  const r=run(JSON.stringify(JSON.parse(spec.example).BD),{view:"Exibir",min:25});
  assert.equal(r.rows[0][0],"Estúdio Lua");
  assert.equal(r.metrics["Fora da faixa"],1);
  assert.throws(()=>run('{"Empresas":{"e":{"Funcionarios":1}}}'));
});
