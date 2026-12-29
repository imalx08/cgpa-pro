import {useEffect,useState} from 'react'
import {api} from '../api.js'
import {f} from '../scales.js'

export default function Backlogs({profile}){
  const scale=profile.grades,grades=Object.keys(scale),rule=profile.backlogRule||'replace',pass=profile.passPoints??1
  const [list,setList]=useState(null),[subjects,setSubjects]=useState([]),[sum,setSum]=useState({cgpa:0,credits:0})
  const [g,setG]=useState(grades[1]||grades[0]),[n,setN]=useState({subject:'',code:'',credits:3}),[msg,setMsg]=useState('')
  const load=()=>Promise.all([
    api('/backlogs').then(setList),
    api('/subjects?size=500&sort=gp,asc').then(setSubjects),
    api('/summary').then(setSum)]).catch(e=>{setList(l=>l||[]);setMsg(e.message)})
  useEffect(()=>{load()},[])
  if(!list)return null
  const tracked=new Set(list.map(b=>b.subjectId).filter(Boolean))
  const failing=subjects.filter(s=>s.gp<pass&&!tracked.has(s.id))
  const fail=e=>setMsg(e.message)
  const track=s=>api('/backlogs','POST',{subject:s.name,code:s.code||'',credits:s.credits,attempts:1,status:'pending',failGp:s.gp,clearedGp:0,subjectId:s.id}).then(load).catch(fail)
  const add=()=>{if(!n.subject.trim())return
    api('/backlogs','POST',{subject:n.subject,code:n.code,credits:+n.credits||0,attempts:1,status:'pending',failGp:0,clearedGp:0}).then(()=>{setN({subject:'',code:'',credits:3});load()}).catch(fail)}
  const clear=b=>api('/backlogs/'+b.id+'/clear','POST',{grade:g}).then(()=>{setMsg(`${b.subject} cleared with ${g}`);load()}).catch(fail)
  const pending=list.filter(b=>b.status!=='cleared')
  let pts=sum.cgpa*sum.credits,c=sum.credits
  pending.forEach(b=>{if(rule==='replace')pts+=b.credits*(scale[g]-b.failGp);else{pts+=b.credits*scale[g];c+=b.credits}})
  const after=c?pts/c:0
  return <>
    <div className="top"><h1>Backlogs</h1></div>
    {msg&&<div className="ok">{msg}</div>}
    {failing.length>0&&<section className="card"><h2>Failed subjects you are not tracking</h2>
      {failing.map(s=><div className="saved" key={s.id}><span>{s.name} <small>{s.semesterName}, {s.credits} credits</small></span>
        <button onClick={()=>track(s)}>Track as backlog</button></div>)}</section>}
    <section className="card"><h2>Add a backlog by hand</h2>
      <div className="row" style={{gridTemplateColumns:'2fr 1fr .8fr auto'}}>
        <input placeholder="Subject" value={n.subject} onChange={e=>setN({...n,subject:e.target.value})}/>
        <input placeholder="Code" value={n.code} onChange={e=>setN({...n,code:e.target.value})}/>
        <input type="number" min="0" step="0.5" value={n.credits} onChange={e=>setN({...n,credits:e.target.value})}/>
        <button className="p" onClick={add}>Add</button></div></section>
    <section className="card"><h2>Impact on your CGPA</h2>
      <label>Expected grade when cleared
        <select value={g} onChange={e=>setG(e.target.value)}>{grades.map(x=><option key={x}>{x}</option>)}</select></label>
      <p>Clearing {pending.length} pending backlog{pending.length===1?'':'s'} with <b>{g}</b> takes your CGPA from <b>{f(sum.cgpa)}</b> to <b className="good">{f(after)}</b>.</p>
      <p className="muted" style={{fontSize:'.8rem'}}>Rule: {rule==='replace'?'the cleared grade replaces the failed one':'both attempts count, and the retake is added as a new subject in your latest semester'} (change it in Profile). Marking a backlog cleared applies this to your saved semesters automatically.</p></section>
    <section className="card"><h2>Your backlogs</h2>
      {!list.length?<p className="muted">No backlogs. Nice.</p>:
      <table className="tbl"><thead><tr><th>Subject</th><th>Credits</th><th>Attempts</th><th>Status</th><th/></tr></thead><tbody>
        {list.map(b=><tr key={b.id}><td>{b.subject} <small>{b.code}</small></td><td>{b.credits}</td><td>{b.attempts}</td>
          <td>{b.status==='cleared'?`Cleared (${b.clearedGrade})`:'Pending'}</td>
          <td>{b.status!=='cleared'&&<button className="p" onClick={()=>clear(b)}>Mark cleared ({g})</button>}
            <button className="x" aria-label={`Delete ${b.subject}`} onClick={()=>api('/backlogs/'+b.id,'DELETE').then(load).catch(fail)}>×</button></td></tr>)}
      </tbody></table>}</section>
  </>
}
