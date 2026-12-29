import {useEffect,useMemo,useState} from 'react'
import {api} from '../api.js'
import {f} from '../scales.js'
import {findCombos,finalCgpa,neededPoints} from '../predict.js'

export default function Predictor({profile}){
  const grades=profile.grades
  const levels=useMemo(()=>{
    const seen=new Map()
    Object.entries(grades).forEach(([g,v])=>{if(!seen.has(v))seen.set(v,g)})
    return [...seen.entries()].map(([gp,grade])=>({grade,gp:+gp})).sort((a,b)=>b.gp-a.gp)
  },[grades])
  const start=levels[1]?.grade??levels[0].grade
  const [s,setS]=useState({cgpa:0,credits:0,target:profile.target??8.5})
  const [subs,setSubs]=useState([{name:'Subject 1',credits:4,grade:start},{name:'Subject 2',credits:4,grade:start},{name:'Subject 3',credits:3,grade:start}])
  const [res,setRes]=useState(null)
  useEffect(()=>{api('/summary').then(d=>setS(p=>({...p,cgpa:+d.cgpa.toFixed(2),credits:d.credits}))).catch(()=>{})},[])
  const num=k=>+s[k]||0
  const list=subs.map(x=>({...x,credits:+x.credits||0}))
  const edit=(i,k,v)=>{setSubs(subs.map((x,j)=>j===i?{...x,[k]:v}:x));setRes(null)}
  const gpOf=x=>grades[x.grade]??0
  const fin=finalCgpa(num('cgpa'),num('credits'),list,gpOf)
  const need=neededPoints(num('cgpa'),num('credits'),num('target'),list)
  const suggest=()=>setRes({combos:findCombos(list,levels,need)})
  return <>
    <div className="top"><h1>Grade combinations</h1></div>
    <section className="card"><h2>Where you stand</h2>
      <div className="fields">
        {[['cgpa','Current CGPA'],['credits','Credits completed'],['target','Target CGPA after this semester']]
          .map(([k,l])=><label key={k}>{l}<input type="number" step="any" value={s[k]} onChange={e=>{setS({...s,[k]:e.target.value});setRes(null)}}/></label>)}
      </div></section>
    <section className="card"><h2>This semester's subjects</h2>
      <div className="row head" style={{gridTemplateColumns:'2fr .8fr 1fr 36px'}}><span>Subject</span><span>Credits</span><span>Grade</span><span/></div>
      {subs.map((x,i)=><div className="row" key={i} style={{gridTemplateColumns:'2fr .8fr 1fr 36px'}}>
        <input value={x.name} onChange={e=>edit(i,'name',e.target.value)}/>
        <input type="number" min="0" step="0.5" value={x.credits} onChange={e=>edit(i,'credits',e.target.value)}/>
        <select value={x.grade} onChange={e=>edit(i,'grade',e.target.value)}>{Object.keys(grades).map(g=><option key={g}>{g}</option>)}</select>
        <button className="x" onClick={()=>{setSubs(subs.filter((_,j)=>j!==i));setRes(null)}}>×</button></div>)}
      <div className="actions"><button onClick={()=>{setSubs([...subs,{name:`Subject ${subs.length+1}`,credits:3,grade:start}]);setRes(null)}}>Add subject</button></div>
      <p>With these grades your final CGPA would be <b className={fin>=num('target')?'good':'bad'}>{f(fin)}</b>
        {' '}(target {f(num('target'))}).</p></section>
    <section className="card"><h2>Which grades do I need?</h2>
      <p className="muted" style={{margin:'0 0 10px'}}>Finds the easiest mix of grades that still reaches your target.</p>
      <div className="actions"><button className="p" onClick={suggest} disabled={!subs.length}>Suggest combinations</button></div>
      {res&&res.combos===null&&<p className="bad">Too many subjects to search. Try 6 or fewer.</p>}
      {res&&res.combos&&res.combos.length===0&&<p className="bad">Even the top grade in every subject cannot reach {f(num('target'))} this semester.</p>}
      {res&&res.combos&&res.combos.map((c,i)=><div className="saved" key={i}><b>Option {i+1}</b>
        <span>{c.grades.map((g,j)=>`${list[j].name||'Subject '+(j+1)}: ${g}`).join(', ')}</span>
        <small>SGPA {f(c.points/(list.reduce((t,x)=>t+x.credits,0)||1))}</small></div>)}</section>
  </>
}
