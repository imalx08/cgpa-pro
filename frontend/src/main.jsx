import {useEffect,useState} from 'react'
import {createRoot} from 'react-dom/client'
import {HashRouter} from 'react-router-dom'
import App from './App.jsx'
import Auth from './Auth.jsx'
import {getToken} from './api.js'
import './styles.css'

function Root(){
  const [tok,setTok]=useState(getToken())
  const out=()=>{localStorage.removeItem('cgpa-token');setTok(null)}
  useEffect(()=>{window.addEventListener('logout',out);return()=>window.removeEventListener('logout',out)},[])
  return tok?<App onLogout={out}/>:<Auth onAuth={t=>{localStorage.setItem('cgpa-token',t);setTok(t)}}/>
}
createRoot(document.getElementById('root')).render(<HashRouter><Root/></HashRouter>)
