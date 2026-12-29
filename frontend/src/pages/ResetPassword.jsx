import {useState} from 'react'
import {useParams} from 'react-router-dom'
import {API} from '../api.js'

export default function ResetPassword(){
  const {token}=useParams()
  const [pw,setPw]=useState(''),[again,setAgain]=useState(''),[msg,setMsg]=useState(''),[done,setDone]=useState(false),[busy,setBusy]=useState(false)
  const submit=async e=>{
    e.preventDefault();setMsg('')
    if(pw!==again){setMsg('Passwords do not match');return}
    setBusy(true)
    try{
      const r=await fetch(`${API}/auth/reset`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({token,newPassword:pw})})
      if(r.ok)setDone(true);else{const d=await r.json().catch(()=>({}));setMsg(d.message||'Something went wrong')}
    }catch{setMsg('Could not reach the server')}
    setBusy(false)
  }
  return <main className="auth"><form className="card" onSubmit={submit}>
    <h1>CGPA<span>Pro</span></h1>
    {done?<><div className="ok">Your password has been changed. Every other session was signed out.</div><a href="#/"><button type="button" className="p">Log in</button></a></>:<>
      <p className="muted">Choose a new password.</p>
      <label>New password<input type="password" required minLength={6} value={pw} onChange={e=>setPw(e.target.value)}/></label>
      <label>Repeat password<input type="password" required minLength={6} value={again} onChange={e=>setAgain(e.target.value)}/></label>
      {msg&&<div className="err">{msg}</div>}
      <button className="p" disabled={busy}>Set new password</button></>}
  </form></main>
}
