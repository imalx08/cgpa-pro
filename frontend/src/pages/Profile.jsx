import {useEffect,useState} from 'react'
import {api} from '../api.js'

const parse=t=>{
  const m={}
  for(const part of t.split(/[,\n]/).map(s=>s.trim()).filter(Boolean)){
    const [k,v]=part.split('=').map(s=>s.trim()),n=Number(v)
    if(!k||v===undefined||v===''||Number.isNaN(n))throw new Error(`Cannot read "${part}". Use the form O=10`)
    m[k]=n
  }
  return m
}

export default function Profile({profile,setProfile}){
  const [p,setP]=useState({name:profile.name||'',degree:profile.degree||'',branch:profile.branch||'',scale:profile.scale,
    target:profile.target??8.5,backlogRule:profile.backlogRule||'replace',requiredCredits:profile.requiredCredits??160,countFailedCredits:profile.countFailedCredits??true,passPoints:profile.passPoints??1})
  const [scales,setScales]=useState([]),[ns,setNs]=useState({name:'',text:''})
  const [pw,setPw]=useState({oldPassword:'',newPassword:''}),[msg,setMsg]=useState(''),[smsg,setSmsg]=useState(''),[pmsg,setPmsg]=useState('')
  const loadScales=()=>api('/scales').then(setScales).catch(()=>{})
  const [rmsg,setRmsg]=useState('')
  const recalc=()=>api('/semesters/recalculate','POST').then(d=>setRmsg(
    `Updated ${d.updated} subject${d.updated===1?'':'s'}`+(d.skipped.length?`; ${d.skipped.length} skipped (grade not in this system): ${d.skipped.join(', ')}`:''))).catch(e=>setRmsg(e.message))
  const [share,setShare]=useState({enabled:false,token:null}),[shmsg,setShmsg]=useState('')
  const loadShare=()=>api('/share').then(setShare).catch(()=>{})
  const link=share.token?`${window.location.origin}/#/share/${share.token}`:''
  const copy=()=>navigator.clipboard.writeText(link).then(()=>setShmsg('Copied ✓')).catch(()=>setShmsg('Select the link and copy it'))
  useEffect(()=>{loadScales();loadShare()},[])
  const set=(k,v)=>{setP({...p,[k]:v});setMsg('')}
  const save=()=>api('/profile','PUT',{...p,target:+p.target,requiredCredits:+p.requiredCredits,passPoints:+p.passPoints}).then(d=>{setProfile(d);setMsg('Saved ✓')}).catch(e=>setMsg(e.message))
  const addScale=async()=>{
    try{await api('/scales','POST',{name:ns.name,points:parse(ns.text)});setNs({name:'',text:''});setSmsg('Grading system added ✓');loadScales()}
    catch(e){setSmsg(e.message)}}
  const delScale=id=>api('/scales/'+id,'DELETE').then(()=>{loadScales();api('/profile').then(setProfile)}).catch(e=>setSmsg(e.message))
  const change=()=>api('/profile/password','PUT',pw).then(()=>{setPmsg('Password changed ✓');setPw({oldPassword:'',newPassword:''})}).catch(e=>setPmsg(e.message))
  const custom=scales.filter(s=>!s.builtIn)
  return <>
    <div className="top"><h1>Profile</h1></div>
    <section className="card"><h2>Your details</h2>
      <p className="muted" style={{margin:'0 0 10px'}}>{profile.email}</p>
      <div className="fields">
        {[['name','Name'],['degree','Degree (e.g. B.Tech)'],['branch','Branch (e.g. CSE)']].map(([k,l])=><label key={k}>{l}<input value={p[k]} onChange={e=>set(k,e.target.value)}/></label>)}
        <label>Target CGPA<input type="number" step="0.1" value={p.target} onChange={e=>set('target',e.target.value)}/></label>
        <label>Credits needed to graduate<input type="number" value={p.requiredCredits} onChange={e=>set('requiredCredits',e.target.value)}/></label>
        <label>Backlog rule<select value={p.backlogRule} onChange={e=>set('backlogRule',e.target.value)}>
          <option value="replace">Cleared grade replaces failed grade</option><option value="both">Both attempts count</option></select></label>
        <label>Grading system<select value={p.scale} onChange={e=>set('scale',e.target.value)}>
          {(scales.length?scales:[{name:p.scale}]).map(s=><option key={s.name}>{s.name}</option>)}</select></label>
      </div>
      <p className="muted" style={{fontSize:'.8rem'}}>Grade points are worked out by the server from the grading system you pick when you save a semester. Semesters already saved keep their points.</p>
      <div className="actions">{Object.entries(profile.grades).map(([g,v])=><span className="chip" key={g}>{g} = {v}</span>)}</div>
      <div className="actions"><button className="p" onClick={save}>Save profile</button><small>{msg}</small></div></section>
    <section className="card"><h2>Credit rules</h2>
      <label className="check"><input type="checkbox" checked={p.countFailedCredits} onChange={e=>set('countFailedCredits',e.target.checked)}/>Count failed subjects' credits in CGPA</label>
      <div className="fields"><label>Pass mark (minimum grade points)<input type="number" step="0.1" value={p.passPoints} onChange={e=>set('passPoints',e.target.value)}/></label></div>
      <p className="muted" style={{fontSize:'.8rem'}}>When switched off, subjects below the pass mark are left out of SGPA and CGPA. Save your profile to apply this.</p>
      <div className="actions"><button onClick={recalc}>Recalculate saved grades</button><small>{rmsg}</small></div>
      <p className="muted" style={{fontSize:'.8rem'}}>After changing your grading system, recalculate so earlier semesters use the new points.</p></section>
    <section className="card"><h2>Custom grading systems</h2>
      <p className="muted" style={{margin:'0 0 10px'}}>Different university? Define your own letters and points, then pick it above.</p>
      {custom.map(s=><div className="saved" key={s.id}><span>{s.name}: {Object.entries(s.points).map(([g,v])=>`${g}=${v}`).join(', ')}</span>
        <button className="x" onClick={()=>delScale(s.id)}>×</button></div>)}
      <div className="fields">
        <label>Name<input value={ns.name} placeholder="My university" onChange={e=>setNs({...ns,name:e.target.value})}/></label>
        <label>Grades and points<input value={ns.text} placeholder="S=10, A=9, B=8, C=7, D=6, F=0" onChange={e=>setNs({...ns,text:e.target.value})}/></label>
      </div>
      <div className="actions"><button onClick={addScale}>Add grading system</button><small>{smsg}</small></div></section>
    <section className="card"><h2>Share your progress</h2>
      <p className="muted" style={{margin:'0 0 10px',fontSize:'.85rem'}}>Anyone with the link can see your name, degree, CGPA and semester SGPAs. They cannot see your email, subjects or grades, and they cannot change anything.</p>
      {share.enabled&&<div className="fields"><label>Your link<input readOnly value={link} onFocus={e=>e.target.select()}/></label></div>}
      <div className="actions">
        <button className="p" onClick={()=>api('/share','POST').then(s=>{setShare(s);setShmsg('')}).catch(e=>setShmsg(e.message))}>{share.enabled?'Create a new link':'Turn on sharing'}</button>
        {share.enabled&&<><button onClick={copy}>Copy link</button>
          <button onClick={()=>api('/share','DELETE').then(()=>{setShare({enabled:false,token:null});setShmsg('Sharing is off')}).catch(e=>setShmsg(e.message))}>Turn off</button></>}
        <small>{shmsg}</small></div></section>
    <section className="card"><h2>Change password</h2>
      <div className="fields">
        <label>Current password<input type="password" value={pw.oldPassword} onChange={e=>setPw({...pw,oldPassword:e.target.value})}/></label>
        <label>New password<input type="password" value={pw.newPassword} onChange={e=>setPw({...pw,newPassword:e.target.value})}/></label>
      </div>
      <div className="actions"><button onClick={change}>Change password</button><small>{pmsg}</small></div></section>
  </>
}
