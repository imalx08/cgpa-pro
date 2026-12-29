import {useEffect,useState} from 'react'
import {useParams} from 'react-router-dom'
import {LineChart,Line,XAxis,YAxis,Tooltip,Legend,ResponsiveContainer} from 'recharts'
import {API} from '../api.js'
import {f} from '../scales.js'

export default function PublicView(){
  const {token}=useParams()
  const [d,setD]=useState(null),[err,setErr]=useState('')
  useEffect(()=>{
    fetch(`${API}/public/${token}`).then(async r=>{
      if(!r.ok)throw new Error(r.status===404?'This link is not active.':'Could not load this page.')
      setD(await r.json())
    }).catch(e=>setErr(e.message))
  },[token])
  if(err)return <main className="auth"><div className="card"><h1>CGPA<span>Pro</span></h1><p className="bad">{err}</p></div></main>
  if(!d)return <p className="muted" style={{padding:24}}>Loading…</p>
  const s=d.summary,rows=s.semesters
  return <main>
    <div className="top"><h1>{d.name}</h1><small>{[d.degree,d.branch].filter(Boolean).join(' · ')}</small></div>
    <section className="hero">
      <div><small>Cumulative CGPA</small><div className="big">{f(s.cgpa)}</div></div>
      <div className="stats"><div><small>Credits</small><b>{s.credits}</b></div><div><small>Semesters</small><b>{rows.length}</b></div>
        {s.best&&<div><small>Best semester</small><b>{s.best} · {f(s.bestSgpa)}</b></div>}</div>
    </section>
    {rows.length>0&&<>
      <section className="card"><h2>SGPA and CGPA trend</h2><div style={{height:230}}><ResponsiveContainer>
        <LineChart data={rows.map(r=>({n:r.name,SGPA:+f(r.sgpa),CGPA:+f(r.cgpa)}))}>
          <XAxis dataKey="n" stroke="#8b93b3"/><YAxis domain={[0,10]} stroke="#8b93b3"/><Tooltip/><Legend/>
          <Line dataKey="SGPA" stroke="#818cf8" strokeWidth={3}/><Line dataKey="CGPA" stroke="#34d399" strokeWidth={3}/></LineChart></ResponsiveContainer></div></section>
      <section className="card"><table className="tbl"><thead><tr><th>Semester</th><th>SGPA</th><th>Credits</th><th>CGPA so far</th></tr></thead>
        <tbody>{rows.map(r=><tr key={r.id}><td>{r.name}</td><td>{f(r.sgpa)}</td><td>{r.credits}</td><td>{f(r.cgpa)}</td></tr>)}</tbody></table></section></>}
    <p className="muted" style={{textAlign:'center',fontSize:'.85rem'}}>Shared from CGPA Pro. This page is read-only.</p>
  </main>
}
