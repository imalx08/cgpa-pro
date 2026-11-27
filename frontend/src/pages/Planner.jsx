import {useEffect,useState} from 'react'
import {LineChart,Line,XAxis,YAxis,Tooltip,ReferenceLine,ResponsiveContainer} from 'recharts'
import {api} from '../api.js'
import {SCALES,DEF,f} from '../scales.js'

export default function Planner({profile}){
  const max=Math.max(...Object.values(SCALES[profile.scale]||SCALES[DEF]))
  const [s,setS]=useState({cgpa:0,credits:0,target:profile.target??8.5,sems:2,per:22,x:max-1})
  useEffect(()=>{api('/summary').then(d=>setS(p=>({...p,cgpa:+d.cgpa.toFixed(2),credits:d.credits}))).catch(()=>{})},[])
  const set=(k,v)=>setS(p=>({...p,[k]:v}))
  const n=k=>+s[k]||0
  const rem=n('sems')*n('per')
  const req=rem>0?(n('target')*(n('credits')+rem)-n('cgpa')*n('credits'))/rem:0
  const proj=Array.from({length:Math.max(0,Math.min(12,Math.round(n('sems'))))},(_,k)=>{
    const add=(k+1)*n('per');return{n:`Sem +${k+1}`,CGPA:+((n('cgpa')*n('credits')+n('x')*add)/((n('credits')+add)||1)).toFixed(2)}})
  return <>
    <div className="top"><h1>Goal planner</h1></div>
    <section className="card"><h2>Your plan</h2>
      <div className="fields">
        {[['cgpa','Current CGPA'],['credits','Credits completed'],['target','Target CGPA'],['sems','Semesters remaining'],['per','Credits per semester']]
          .map(([k,l])=><label key={k}>{l}<input type="number" step="any" value={s[k]} onChange={e=>set(k,e.target.value)}/></label>)}
      </div>
      <p className="muted" style={{fontSize:'.8rem'}}>Current CGPA and credits are filled from your saved semesters.</p></section>
    <section className="hero"><div><small>Average SGPA you need, every remaining semester</small>
      <div className="big">{rem>0?f(req):'–'}</div>
      <small>{rem<=0?'Add the semesters you have left.':req<=0?'Your target is already secured.':req>max?`Not reachable: the top grade point is ${max}.`:'Keep your SGPA at or above this.'}</small></div></section>
    <section className="card"><h2>What if?</h2>
      <label>If you score an SGPA of <b>{f(n('x'),1)}</b> in every remaining semester
        <input type="range" min="0" max={max} step="0.1" value={s.x} onChange={e=>set('x',e.target.value)}/></label>
      <p>You finish with a CGPA of <b className={proj.length&&proj.at(-1).CGPA>=n('target')?'good':'bad'}>{proj.length?f(proj.at(-1).CGPA):'–'}</b></p>
      <div style={{height:220}}><ResponsiveContainer><LineChart data={proj}>
        <XAxis dataKey="n" stroke="#8b93b3"/><YAxis domain={[0,max]} stroke="#8b93b3"/><Tooltip/>
        <ReferenceLine y={n('target')} stroke="#f87171" strokeDasharray="4 4" label="Target"/>
        <Line dataKey="CGPA" stroke="#34d399" strokeWidth={3}/></LineChart></ResponsiveContainer></div></section>
  </>
}
