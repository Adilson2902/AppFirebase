// Núcleo independente para uso local no navegador ou Node.js.
"use strict";
const laboratorio = (() => {
  const spec = {
    "id": "empresas",
    "example": "{\"BD\":{\"Empresas\":{\n  \"e1\":{\"nome\":\"Estúdio Lua\",\"id\":\"e1\",\"Funcionarios\":{\n    \"f1\":{\"id\":\"f1\",\"nome\":\"Teste A\",\"id_empresa\":\"e1\",\"idade\":24,\"urlimagem\":\"exemplo\"},\n    \"f2\":{\"id\":\"f2\",\"nome\":\"Teste B\",\"id_empresa\":\"e1\",\"idade\":28}}},\n  \"e2\":{\"nome\":\"Oficina Sol\",\"id\":\"e2\",\"Funcionarios\":{\n    \"f3\":{\"id\":\"f3\",\"nome\":\"Teste C\",\"id_empresa\":\"e1\",\"idade\":32}}},\n  \"e3\":{\"nome\":\"Loja Mar\",\"id\":\"e3\"}\n}}}",
    "params": [
      [
        "min",
        "Idade mínima",
        18,
        0,
        125,
        1
      ],
      [
        "max",
        "Idade máxima",
        70,
        0,
        125,
        1
      ],
      [
        "view",
        "Empresas",
        "Ocultar",
        [
          "Ocultar",
          "Exibir"
        ]
      ]
    ],
    "measure": 1,
    "max": 200000
  };
  function check(ok, message) {
    if (!ok) throw new Error(message);
  }
  const round = n => Math.round((n + Number.EPSILON) * 100) / 100;
  const sum = list => list.reduce((n,x) => n+x, 0);
  const mean = list => list.length ? sum(list) / list.length : 0;
  const fold = s => String(s).normalize("NFD").replace(/[\u0300-\u036f]/g,"").toLowerCase();
  function number(x, min=-1e9, max=1e9, integer=false) {
    const text=String(x).trim().replace(",",".");
    const n=Number(text);
    check(/^[+-]?(?:\d+\.?\d*|\.\d+)$/.test(text) && n>=min && n<=max && (!integer || Number.isInteger(n)),
      "Informe "+(integer?"um inteiro":"um número")+" de "+min+" a "+max+".");
    return n;
  }
  const pct = (n,d)=>d ? round(n*100/d) : 0;

  function compute(input, p) {
    let data;
    try { data=JSON.parse(input); } catch { throw Error("JSON inválido. Confira as aspas e vírgulas."); }
    const object=x=>x!==null && typeof x==="object" && !Array.isArray(x);

    check(p.min<=p.max,"Confira a faixa de idade.");
    const source=data?.BD?.Empresas??data?.Empresas;
    check(object(source),"Inclua Empresas no JSON.");
    const all=Object.entries(source);
    check(all.length>0 && all.length<=500 && all.every(([,e])=>object(e)),"Use de 1 a 500 empresas.");
    const clean=v=>typeof v==="string"?v.trim():"";
    const names=all.map(([,e])=>fold(clean(e.nome)));
    let total=0, wrong=0, photos=0, unnamed=0, outside=0;
    const rows=all.map(([id,e],i)=>{
      check(e.Funcionarios==null||object(e.Funcionarios),"Confira a coleção Funcionarios da empresa "+(i+1)+".");
      const people=Object.entries(e.Funcionarios??{});
      total+=people.length; check(total<=5000,"Use até 5000 funcionários.");
      const ages=[];
      let link=0,keys=0,missing=0,pics=0,range=0;
      for(const [key,f] of people) {
        check(object(f),"Registro inválido na empresa "+(i+1)+".");
        if(f.id_empresa!==id) link++;
        if(f.id!==key) keys++;
        if(!clean(f.nome)) missing++;
        if(clean(f.urlimagem)) pics++;
        if(Number.isInteger(f.idade)&&f.idade>=0&&f.idade<=125) {
          ages.push(f.idade); if(f.idade<p.min||f.idade>p.max) range++;
        } else range++;
      }
      photos+=pics; wrong+=link; unnamed+=missing; outside+=range;
      const status=[];
      if(e.id!==id) status.push("ID divergente");
      if(!names[i]) status.push("Sem nome");
      else if(names.filter(x=>x===names[i]).length>1) status.push("Homônimo");
      if(!people.length) status.push("Sem equipe");
      return [p.view==="Exibir"&&names[i]?clean(e.nome):"Empresa "+(i+1),people.length,link,keys,missing,
        ages.length?round(mean(ages)):"—",range,pct(pics,people.length),status.join(", ")||"OK"];
    });
    return {metrics:{"Funcionários":total,"Empresas":rows.length,"Vínculos errados":wrong,"Sem nome":unnamed,"Fora da faixa":outside,"Com foto (%)":pct(photos,total)},
      cols:["Empresa","Equipe","Vínculos errados","IDs divergentes","Sem nome","Idade média","Fora da faixa","Foto (%)","Diagnóstico"],rows,
      note:"A faixa inclui as idades mínima e máxima. Idades inválidas contam fora da faixa e ficam fora da média. "+rows.filter(x=>!x[1]).length+" empresas sem equipe."};
  }

  function run(input=spec.example, options={}) {
    check(typeof input==="string" && input.trim().length>0 && input.length<=spec.max,
      "Informe dados de entrada dentro do limite indicado.");
    const p={};
    for (const [key,label,value,lo,hi,step] of spec.params) {
      const raw=options[key] ?? value;
      if (Array.isArray(lo)) {
        check(lo.includes(raw),"Escolha uma opção para "+label+".");
        p[key]=raw;
      } else if (typeof value==="number") {
        p[key]=number(raw,lo,hi,step===1);
      } else {
        p[key]=String(raw).trim();
        check(p[key].length<=100,"Reduza o campo "+label+".");
      }
    }
    const output=compute(input.trim(),p);
    check(output.rows.length && output.rows.length<=5000,"A análise deve produzir de 1 a 5000 linhas.");
    check(output.rows.every(row=>row.length===output.cols.length),"A tabela tem dimensões inconsistentes.");
    check([...Object.values(output.metrics), ...output.rows.flat()].every(v=>typeof v!=="number" || Number.isFinite(v)),
      "Os valores ultrapassaram a precisão disponível.");
    return output;
  }
  function csv(cols,rows) {
    const cell=v=>{
      let s=String(v);
      if(typeof v==="string" && /^[\s\uFEFF]*[=+@-]/u.test(s)) s="'"+s;
      return '"'+s.replaceAll('"','""')+'"';
    };
    return "\uFEFF"+[cols,...rows].map(row=>row.map(cell).join(";")).join("\r\n");
  }
  function select(rows,term="",column=-1,direction=1) {
    const wanted=fold(term.trim());
    const filtered=rows.filter(row=>row.some(value=>fold(value).includes(wanted)));
    if(column>=0) filtered.sort((a,b)=>direction * (typeof a[column]==="number" && typeof b[column]==="number"
      ? a[column]-b[column] : String(a[column]).localeCompare(String(b[column]),"pt-BR",{numeric:true})));
    return filtered;
  }
  return {spec,run,csv,select};
})();
if (typeof module !== "undefined") module.exports=laboratorio;
