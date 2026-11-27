import {useState} from 'react'
import {api} from '../api.js'
import {SCALES} from '../scales.js'

export default function Profile({profile,setProfile}){
  const [p,setP]=useState({name:profile.name||'',degree:profile.degree||'',branch:profile.branch||'',scale:profile.scale||'Standard 10-point',target:profile.target??8.5,backlogRule:profile.backlogRule||'replace'})
  const [pw,setPw]=useState({oldPassword:'',newPassword:''}),[msg,setMsg]=useState(''),[pmsg,setPmsg]=useState('')
  const set=(k,v)=>{setP({...p,[k]:v});setMsg('')}
  const save=()=>api('/profile','PUT',{...p,target:+p.target}).then(d=>{setProfile(d);setMsg('Saved ✓')}).catch(e=>setMsg(e.message))
  const change=()=>api('/profile/password','PUT',pw).then(()=>{setPmsg('Password changed ✓');setPw({oldPassword:'',newPassword:''})}).catch(e=>setPmsg(e.message))
  return <>
    <div className="top"><h1>Profile</h1></div>
    <section className="card"><h2>Your details</h2>
      <p className="muted" style={{margin:'0 0 10px'}}>{profile.email}</p>
      <div className="fields">
        {[['name','Name'],['degree','Degree (e.g. B.Tech)'],['branch','Branch (e.g. CSE)']].map(([k,l])=><label key={k}>{l}<input value={p[k]} onChange={e=>set(k,e.target.value)}/></label>)}
        <label>Target CGPA<input type="number" step="0.1" value={p.target} onChange={e=>set('target',e.target.value)}/></label>
        <label>Backlog rule<select value={p.backlogRule} onChange={e=>set('backlogRule',e.target.value)}><option value="replace">Cleared grade replaces failed grade</option><option value="both">Both attempts count</option></select></label>
        <label>Grading system<select value={p.scale} onChange={e=>set('scale',e.target.value)}>{Object.keys(SCALES).map(k=><option key={k}>{k}</option>)}</select></label>
      </div>
      <p className="muted" style={{fontSize:'.8rem'}}>A new grading system applies to grades you enter from now on; saved points are not recalculated.</p>
      <div className="actions"><button className="p" onClick={save}>Save profile</button><small>{msg}</small></div></section>
    <section className="card"><h2>Change password</h2>
      <div className="fields">
        <label>Current password<input type="password" value={pw.oldPassword} onChange={e=>setPw({...pw,oldPassword:e.target.value})}/></label>
        <label>New password<input type="password" value={pw.newPassword} onChange={e=>setPw({...pw,newPassword:e.target.value})}/></label>
      </div>
      <div className="actions"><button onClick={change}>Change password</button><small>{pmsg}</small></div></section>
  </>
}
