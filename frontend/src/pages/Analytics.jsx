import {useEffect,useState} from 'react'
import {Link} from 'react-router-dom'
import {LineChart,Line,BarChart,Bar,XAxis,YAxis,Tooltip,Legend,ResponsiveContainer} from 'recharts'
import {api} from '../api.js'
import {f} from '../scales.js'

export default function Analytics(){
  const [d,setD]=useState(null),[err,setErr]=useState('')
  useEffect(()=>{api('/analytics').then(setD).catch(e=>setErr(e.message))},[])
  if(err)return <p className="bad">{err}</p>
  if(!d)return null
  const rows=d.summary.semesters,subs=d.subjects,c=d.credits
  const best=subs.slice(0,5).map(s=>({n:s.name,p:+f(s.avgGp)}))
  const weak=subs.length>5?subs.slice(-5).reverse().map(s=>({n:s.name,p:+f(s.avgGp)})):[]
  return <>
    <div className="top"><h1>Analytics</h1><div className="actions" style={{margin:0}}>
      <Link to="/compare"><button>Compare semesters</button></Link><Link to="/planner"><button>What-if planner</button></Link></div></div>
    <section className="hero"><div><small>Academic summary</small><p style={{margin:'6px 0 0',maxWidth:560}}>{d.headline}</p></div></section>
    {rows.length>0&&<>
    <section className="card"><h2>Credit completion</h2>
      <div className="bar"><i style={{width:`${c.percent}%`}}/></div>
      <p>{f(c.earned,0)} of {f(c.required,0)} required credits earned ({f(c.percent,0)}%). {f(c.attempted,0)} attempted in total.</p></section>
    <section className="card"><h2>CGPA trend</h2><div style={{height:230}}><ResponsiveContainer>
      <LineChart data={rows.map(r=>({n:r.name,SGPA:+f(r.sgpa),CGPA:+f(r.cgpa)}))}>
        <XAxis dataKey="n" stroke="#8b93b3"/><YAxis domain={[0,10]} stroke="#8b93b3"/><Tooltip/><Legend/>
        <Line dataKey="SGPA" stroke="#818cf8" strokeWidth={3}/><Line dataKey="CGPA" stroke="#34d399" strokeWidth={3}/></LineChart></ResponsiveContainer></div></section>
    <div className="grid">
      <section className="card"><h2>Strongest subjects</h2><div style={{height:210}}><ResponsiveContainer>
        <BarChart data={best} layout="vertical"><XAxis type="number" stroke="#8b93b3"/><YAxis type="category" dataKey="n" width={100} stroke="#8b93b3"/><Tooltip/>
          <Bar dataKey="p" name="Avg grade points" fill="#34d399" radius={[0,6,6,0]}/></BarChart></ResponsiveContainer></div></section>
      {weak.length>0&&<section className="card"><h2>Needs attention</h2><div style={{height:210}}><ResponsiveContainer>
        <BarChart data={weak} layout="vertical"><XAxis type="number" stroke="#8b93b3"/><YAxis type="category" dataKey="n" width={100} stroke="#8b93b3"/><Tooltip/>
          <Bar dataKey="p" name="Avg grade points" fill="#f87171" radius={[0,6,6,0]}/></BarChart></ResponsiveContainer></div></section>}
    </div>
    <section className="card"><h2>Grade distribution</h2><div style={{height:200}}><ResponsiveContainer>
      <BarChart data={d.grades}><XAxis dataKey="grade" stroke="#8b93b3"/><YAxis allowDecimals={false} stroke="#8b93b3"/><Tooltip/>
        <Bar dataKey="count" name="Subjects" fill="#818cf8" radius={[8,8,0,0]}/></BarChart></ResponsiveContainer></div></section>
    <section className="card"><h2>Subject performance</h2>
      <table className="tbl"><thead><tr><th>Subject</th><th>Avg points</th><th>Credits</th><th>Attempts</th></tr></thead>
        <tbody>{subs.map(s=><tr key={s.name}><td>{s.name}</td><td>{f(s.avgGp)}</td><td>{s.credits}</td><td>{s.attempts}</td></tr>)}</tbody></table></section></>}
  </>
}
