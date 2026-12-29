import {useState} from 'react'
import {API} from './api.js'

const TITLES={login:'Log in to see your semesters.',register:'Create an account to save your semesters.',forgot:'Enter your email and we will send you a reset link.'}

export default function Auth({onAuth}){
  const [mode,setMode]=useState('login'),[email,setEmail]=useState(''),[password,setPassword]=useState('')
  const [err,setErr]=useState(''),[info,setInfo]=useState(''),[busy,setBusy]=useState(false)
  const switchTo=m=>{setMode(m);setErr('');setInfo('')}
  const submit=async e=>{
    e.preventDefault();setBusy(true);setErr('');setInfo('')
    try{
      const r=await fetch(`${API}/auth/${mode}`,{method:'POST',headers:{'Content-Type':'application/json'},
        body:JSON.stringify(mode==='forgot'?{email}:{email,password})})
      if(mode==='forgot'&&r.ok)setInfo('If that email is registered, a reset link is on its way. Check your inbox.')
      else{
        const d=await r.json().catch(()=>({}))
        if(!r.ok)setErr(d.message||'Something went wrong');else onAuth(d)
      }
    }catch{setErr('Backend not reachable at '+API)}
    setBusy(false)
  }
  return <main className="auth"><form className="card" onSubmit={submit}>
    <h1>CGPA<span>Pro</span></h1>
    <p className="muted">{TITLES[mode]}</p>
    <label>Email<input type="email" required value={email} onChange={e=>setEmail(e.target.value)}/></label>
    {mode!=='forgot'&&<label>Password<input type="password" required minLength={6} value={password} onChange={e=>setPassword(e.target.value)}/></label>}
    {err&&<div className="err">{err}</div>}
    {info&&<div className="ok">{info}</div>}
    <button className="p" disabled={busy}>{mode==='login'?'Log in':mode==='register'?'Create account':'Send reset link'}</button>
    {mode==='login'&&<button type="button" className="link" onClick={()=>switchTo('forgot')}>Forgot password?</button>}
    <button type="button" onClick={()=>switchTo(mode==='login'?'register':'login')}>
      {mode==='login'?'New here? Create an account':mode==='register'?'Have an account? Log in':'Back to log in'}</button>
  </form></main>
}
