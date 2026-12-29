import {useEffect,useState} from 'react'
import {NavLink,Routes,Route,Navigate} from 'react-router-dom'
import {api} from './api.js'
import Dashboard from './pages/Dashboard.jsx'
import Calculator from './pages/Calculator.jsx'
import Semesters from './pages/Semesters.jsx'
import Reports from './pages/Reports.jsx'
import Planner from './pages/Planner.jsx'
import Backlogs from './pages/Backlogs.jsx'
import Compare from './pages/Compare.jsx'
import Analytics from './pages/Analytics.jsx'
import Predictor from './pages/Predictor.jsx'
import Profile from './pages/Profile.jsx'

const links=[['/','📊 Dashboard'],['/analytics','📈 Analytics'],['/calculator','🧮 Calculator'],['/semesters','📚 Semesters'],['/planner','🎯 Goal planner'],['/predictor','🧪 Grade combos'],['/compare','⚖️ Compare'],['/backlogs','♻️ Backlogs'],['/reports','📄 Reports'],['/profile','👤 Profile']]

export default function App({onLogout}){
  const [profile,setProfile]=useState(null)
  useEffect(()=>{api('/profile').then(setProfile).catch(()=>onLogout())},[])
  const toggleTheme=()=>{const n=document.documentElement.dataset.theme==='light'?'dark':'light';document.documentElement.dataset.theme=n;localStorage.setItem('cgpa-theme',n)}
  if(!profile)return <p className="muted" style={{padding:24}}>Loading…</p>
  return <div className="shell">
    <aside>
      <h1>CGPA<span>Pro</span></h1>
      {links.map(([to,label])=><NavLink key={to} to={to} end={to==='/'}>{label}</NavLink>)}
      <button className="grow" onClick={toggleTheme}>🌓 Light / dark</button>
      <button onClick={onLogout}>Log out</button>
    </aside>
    <section className="page">
      <Routes>
        <Route path="/" element={<Dashboard profile={profile}/>}/>
        <Route path="/calculator" element={<Calculator profile={profile}/>}/>
        <Route path="/semesters" element={<Semesters profile={profile}/>}/>
        <Route path="/analytics" element={<Analytics/>}/>
        <Route path="/predictor" element={<Predictor profile={profile}/>}/>
        <Route path="/planner" element={<Planner profile={profile}/>}/>
        <Route path="/compare" element={<Compare/>}/>
        <Route path="/backlogs" element={<Backlogs profile={profile}/>}/>
        <Route path="/reports" element={<Reports profile={profile}/>}/>
        <Route path="/profile" element={<Profile profile={profile} setProfile={setProfile}/>}/>
        <Route path="*" element={<Navigate to="/"/>}/>
      </Routes>
    </section>
  </div>
}
