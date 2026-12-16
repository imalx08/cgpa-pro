import {useEffect,useState} from 'react'
import {Link} from 'react-router-dom'
import {LineChart,Line,BarChart,Bar,XAxis,YAxis,Tooltip,Legend,ResponsiveContainer} from 'recharts'
import {api} from '../api.js'
import {SCALES,DEF,f} from '../scales.js'

export default function Dashboard({profile}){
  const [sum,setSum]=useState(null),[sems,setSems]=useState([])
  useEffect(()=>{api('/summary').then(setSum).catch(()=>{});api('/semesters').then(setSems).catch(()=>{})},[])
  if(!sum)return null
  const target=profile.target??8.5,pct=Math.min(100,100*sum.cgpa/target)
  const max=Math.max(...Object.values(SCALES[profile.scale]||SCALES[DEF])),rows=sum.semesters
  const ach=[
    ['🚀','First semester','Save your first semester',rows.length>=1],
    ['📚','Three semesters','Save 3 semesters',rows.length>=3],
    ['🔥','9+ SGPA','Score 9 or more in a semester',rows.some(r=>r.sgpa>=9)],
    ['💯','Perfect semester','Score a perfect SGPA',rows.some(r=>r.sgpa>=max-0.005)],
    ['📈','On the rise','Improve SGPA 3 semesters in a row',rows.some((_,i)=>i>=2&&rows[i].sgpa>rows[i-1].sgpa&&rows[i-1].sgpa>rows[i-2].sgpa)],
    ['🎯','Target reached','Reach your target CGPA',rows.length>0&&sum.cgpa>=target],
    ['🎓','100 credits','Complete 100 credits',sum.credits>=100]]
  const dist={};sems.forEach(s=>s.subjects.forEach(x=>{dist[x.grade]=(dist[x.grade]||0)+1}))
  return <>
    <div className="top"><h1>Hi, {profile.name||profile.email}</h1></div>
    {!sum.semesters.length?<section className="card"><h2>No semesters yet</h2>
      <p className="muted">Add your first semester to see your CGPA, trends and grade breakdown.</p>
      <Link to="/semesters"><button className="p">Add a semester</button></Link></section>:<>
    <section className="hero">
      <div><small>Cumulative CGPA</small><div className="big">{f(sum.cgpa)}</div>
        <div className="bar"><i style={{width:`${pct}%`}}/></div><small>{f(pct,0)}% of the way to your target of {target}</small></div>
      <div className="stats"><div><small>Credits</small><b>{sum.credits}</b></div><div><small>Semesters</small><b>{sum.semesters.length}</b></div></div>
    </section>
    <div className="stat-grid">
      <div className="card"><small>Best semester</small><b>{sum.best} · {f(sum.bestSgpa)}</b></div>
      <div className="card"><small>Lowest semester</small><b>{sum.lowest} · {f(sum.lowestSgpa)}</b></div>
      <div className="card"><small>Latest SGPA</small><b>{f(sum.semesters.at(-1).sgpa)}</b></div>
    </div>
    <section className="card"><h2>SGPA and CGPA trend</h2><div style={{height:230}}><ResponsiveContainer>
      <LineChart data={sum.semesters.map(r=>({n:r.name,SGPA:+f(r.sgpa),CGPA:+f(r.cgpa)}))}>
        <XAxis dataKey="n" stroke="#8b93b3"/><YAxis domain={[0,10]} stroke="#8b93b3"/><Tooltip/><Legend/>
        <Line dataKey="SGPA" stroke="#818cf8" strokeWidth={3}/><Line dataKey="CGPA" stroke="#34d399" strokeWidth={3}/>
      </LineChart></ResponsiveContainer></div></section>
    <section className="card"><h2>Grade distribution</h2><div style={{height:200}}><ResponsiveContainer>
      <BarChart data={Object.entries(dist).map(([g,n])=>({g,n}))}><XAxis dataKey="g" stroke="#8b93b3"/><YAxis allowDecimals={false} stroke="#8b93b3"/><Tooltip/>
        <Bar dataKey="n" name="Subjects" fill="#34d399" radius={[8,8,0,0]}/></BarChart></ResponsiveContainer></div></section>
    <section className="card"><h2>Achievements ({ach.filter(a=>a[3]).length}/{ach.length})</h2><div className="ach">
      {ach.map(([e,t,d,ok])=><div key={t} className={ok?'badge-card on':'badge-card'} title={d}><span>{e}</span><b>{t}</b><small>{d}</small></div>)}</div></section></>}
  </>
}
