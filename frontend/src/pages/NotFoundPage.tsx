import { ArrowLeft } from 'lucide-react'
import { Link } from 'react-router-dom'
export default function NotFoundPage() { return <section className="not-found content-width"><div className="eyebrow">A wrong turn, perhaps</div><h1>This page isn’t<br /><em>on the list.</em></h1><p>Let’s get you back to the good stuff.</p><Link className="button button-dark" to="/"><ArrowLeft size={16} /> Back to Gather</Link></section> }
