import {useEffect,useState} from 'react'
import {BarChart,Bar,XAxis,YAxis,Tooltip,Legend,ResponsiveContainer} from 'recharts'
import {api} from '../api.js'
import {f} from '../scales.js'

const stats=s=>{let c=0,p=0;s.subjects.forEach(x=>{c+=x.credits;p+=x.credits*x.gp});return{c,sgpa:c?p/c:0}}
const top=s=>s.subjects.reduce((a,x)=>!a||x.gp>a.gp?x:a,null)

export default function Compare(){
  const [list,setList]=useState(null),[a,setA]=useState(''),[b,setB]=useState('')
  useEffect(()=>{api('/semesters').then(d=>{setList(d);if(d.length>1){setA(String(d.at(-2).id));setB(String(d.at(-1).id))}}).catch(()=>setList([]))},[])
  if(!list)return null
  if(list.length<2)return <><div className="top"><h1>Compare semesters</h1></div>
    <p className="muted">Save at least two semesters to compare them.</p></>
  const A=list.find(s=>String(s.id)===a),B=list.find(s=>String(s.id)===b)
  const sel=(v,set)=><select value={v} onChange={e=>set(e.target.value)}>{list.map(s=><option key={s.id} value={s.id}>{s.name}</option>)}</select>
  const sa=A&&stats(A),sb=B&&stats(B),diff=sa&&sb?sb.sgpa-sa.sgpa:0
  const gradeGp={};[A,B].forEach(s=>s&&s.subjects.forEach(x=>{gradeGp[x.grade]=x.gp}))
  const count=(s,g)=>s.subjects.filter(x=>x.grade===g).length
  const data=Object.keys(gradeGp).sort((x,y)=>gradeGp[y]-gradeGp[x]).map(g=>({g,a:A?count(A,g):0,b:B?count(B,g):0}))
  return <>
    <div className="top"><h1>Compare semesters</h1></div>
    <section className="card"><div className="fields"><label>First semester{sel(a,setA)}</label><label>Second semester{sel(b,setB)}</label></div></section>
    {A&&B&&<>
      <section className="hero">
        <div><small>SGPA change</small><div className="big">{diff>=0?'+':''}{f(diff)}</div><small>{B.name} compared with {A.name}</small></div>
        <div className="stats">{[[A,sa],[B,sb]].map(([s,t],i)=><div key={i}><small>{s.name}</small><b>{f(t.sgpa)}</b>
          <small>{t.c} credits, {s.subjects.length} subjects</small><small>Top: {top(s)?.name||'-'}</small></div>)}</div>
      </section>
      <section className="card"><h2>Grade distribution</h2><div style={{height:220}}><ResponsiveContainer>
        <BarChart data={data}><XAxis dataKey="g" stroke="#8b93b3"/><YAxis allowDecimals={false} stroke="#8b93b3"/><Tooltip/><Legend/>
          <Bar dataKey="a" name={A.name} fill="#818cf8" radius={[6,6,0,0]}/><Bar dataKey="b" name={B.name} fill="#34d399" radius={[6,6,0,0]}/></BarChart>
      </ResponsiveContainer></div></section>
      <div className="grid">{[A,B].map(s=><section className="card" key={s.id}><h2>{s.name}</h2>
        <table className="tbl"><thead><tr><th>Subject</th><th>Credits</th><th>Grade</th></tr></thead>
          <tbody>{s.subjects.map((x,i)=><tr key={i}><td>{x.name||'-'}</td><td>{x.credits}</td><td>{x.grade}</td></tr>)}</tbody></table></section>)}</div>
    </>}
  </>
}
