import {useEffect,useState} from 'react'
import {api} from '../api.js'
import {SCALES,DEF,f} from '../scales.js'

export default function Backlogs({profile}){
  const scale=SCALES[profile.scale]||SCALES[DEF],grades=Object.keys(scale),rule=profile.backlogRule||'replace'
  const [list,setList]=useState(null),[sum,setSum]=useState({cgpa:0,credits:0}),[g,setG]=useState(grades[2]||grades[0]),[n,setN]=useState({subject:'',code:'',credits:3})
  const load=()=>api('/backlogs').then(setList).catch(()=>setList([]))
  useEffect(()=>{load();api('/summary').then(setSum).catch(()=>{})},[])
  if(!list)return null
  const add=async()=>{if(!n.subject.trim())return
    await api('/backlogs','POST',{...n,credits:+n.credits||0,failGp:0,attempts:1,status:'pending'});setN({subject:'',code:'',credits:3});load()}
  const upd=(b,patch)=>api('/backlogs/'+b.id,'PUT',{...b,...patch}).then(load)
  const pending=list.filter(b=>b.status!=='cleared')
  let pts=sum.cgpa*sum.credits,c=sum.credits
  pending.forEach(b=>{if(rule==='replace')pts+=b.credits*(scale[g]-b.failGp);else{pts+=b.credits*scale[g];c+=b.credits}})
  const after=c?pts/c:0
  return <>
    <div className="top"><h1>Backlogs</h1></div>
    <section className="card"><h2>Add a backlog</h2>
      <div className="row" style={{gridTemplateColumns:'2fr 1fr .8fr auto'}}>
        <input placeholder="Subject" value={n.subject} onChange={e=>setN({...n,subject:e.target.value})}/>
        <input placeholder="Code" value={n.code} onChange={e=>setN({...n,code:e.target.value})}/>
        <input type="number" min="0" step="0.5" value={n.credits} onChange={e=>setN({...n,credits:e.target.value})}/>
        <button className="p" onClick={add}>Add</button></div></section>
    <section className="card"><h2>Impact on your CGPA</h2>
      <label>Expected grade when cleared
        <select value={g} onChange={e=>setG(e.target.value)}>{grades.map(x=><option key={x}>{x}</option>)}</select></label>
      <p>Clearing {pending.length} pending backlog{pending.length===1?'':'s'} with <b>{g}</b> takes your CGPA from <b>{f(sum.cgpa)}</b> to <b className="good">{f(after)}</b>.</p>
      <p className="muted" style={{fontSize:'.8rem'}}>Rule: {rule==='replace'?'the cleared grade replaces the failed one':'both attempts count'} (change it in Profile). This assumes the failed attempt is already in your saved semesters. After you pass, update that subject's grade in Semesters if your rule replaces it.</p></section>
    <section className="card"><h2>Your backlogs</h2>
      {!list.length?<p className="muted">No backlogs. Nice.</p>:
      <table className="tbl"><thead><tr><th>Subject</th><th>Credits</th><th>Attempts</th><th>Status</th><th/></tr></thead><tbody>
        {list.map(b=><tr key={b.id}><td>{b.subject} <small>{b.code}</small></td><td>{b.credits}</td>
          <td><button className="x" onClick={()=>upd(b,{attempts:Math.max(1,b.attempts-1)})}>-</button> {b.attempts} <button className="x" onClick={()=>upd(b,{attempts:b.attempts+1})}>+</button></td>
          <td>{b.status==='cleared'?`Cleared (${b.clearedGrade})`:'Pending'}</td>
          <td>{b.status==='cleared'?<button onClick={()=>upd(b,{status:'pending',clearedGrade:null,clearedGp:0})}>Reopen</button>
            :<button className="p" onClick={()=>upd(b,{status:'cleared',clearedGrade:g,clearedGp:scale[g]})}>Mark cleared ({g})</button>}
            <button className="x" onClick={async()=>{await api('/backlogs/'+b.id,'DELETE');load()}}>×</button></td></tr>)}
      </tbody></table>}</section>
  </>
}
