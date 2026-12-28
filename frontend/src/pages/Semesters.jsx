import {useEffect,useState} from 'react'
import {api} from '../api.js'
import {SCALES,DEF,f} from '../scales.js'

export default function Semesters({profile}){
  const scale=profile.grades,grades=Object.keys(scale)
  const [list,setList]=useState(null)
  const load=()=>api('/semesters').then(setList).catch(()=>setList([]))
  useEffect(()=>{load()},[])
  const add=async()=>{
    await api('/semesters','POST',{name:`Semester ${list.length+1}`,subjects:[{name:'Subject 1',code:'',credits:3,grade:grades[1]}]});load()}
  if(!list)return null
  return <>
    <div className="top"><h1>Semesters</h1><button className="p" onClick={add}>Add semester</button></div>
    {!list.length&&<p className="muted">No semesters yet. Add one, or save from the Calculator.</p>}
    {list.map(s=><Card key={s.id} sem={s} scale={scale} onChange={load}/>)}
  </>
}

function Card({sem,scale,onChange}){
  const grades=Object.keys(scale)
  const [name,setName]=useState(sem.name),[subs,setSubs]=useState(sem.subjects),[note,setNote]=useState('')
  const gp=x=>scale[x.grade]??x.gp
  const c=subs.reduce((a,x)=>a+(+x.credits||0),0),p=subs.reduce((a,x)=>a+(+x.credits||0)*gp(x),0)
  const edit=(i,k,v)=>{setSubs(subs.map((x,j)=>j===i?{...x,[k]:v}:x));setNote('')}
  const save=()=>api('/semesters/'+sem.id,'PUT',{name,subjects:subs.map(x=>({name:x.name,code:x.code||'',credits:+x.credits||0,grade:x.grade}))})
    .then(()=>{setNote('Saved ✓');onChange()}).catch(e=>setNote(e.message))
  const del=async()=>{if(confirm(`Delete ${name}?`)){await api('/semesters/'+sem.id,'DELETE');onChange()}}
  return <section className="card">
    <div className="semhead"><input className="title" value={name} onChange={e=>{setName(e.target.value);setNote('')}}/><span>SGPA <b>{c?f(p/c):'–'}</b> · {c} credits</span></div>
    <div className="row head"><span>Subject</span><span>Code</span><span>Credits</span><span>Grade</span><span>Points</span><span/></div>
    {subs.map((x,i)=><div className="row" key={i}>
      <input value={x.name||''} onChange={e=>edit(i,'name',e.target.value)} placeholder="Subject"/>
      <input value={x.code||''} onChange={e=>edit(i,'code',e.target.value)} placeholder="Code"/>
      <input type="number" min="0" step="0.5" value={x.credits} onChange={e=>edit(i,'credits',e.target.value)}/>
      <select value={x.grade} onChange={e=>edit(i,'grade',e.target.value)}>{[...new Set([...grades,x.grade])].map(g=><option key={g}>{g}</option>)}</select>
      <span className="pt">{gp(x)}</span>
      <button className="x" onClick={()=>{setSubs(subs.filter((_,j)=>j!==i));setNote('')}}>×</button></div>)}
    <div className="actions">
      <button onClick={()=>{setSubs([...subs,{name:`Subject ${subs.length+1}`,code:'',credits:3,grade:grades[1]}]);setNote('')}}>Add subject</button>
      <button className="p" onClick={save}>Save changes</button><button onClick={del}>Delete semester</button><small>{note}</small></div>
  </section>
}
