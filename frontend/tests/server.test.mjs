import test from 'node:test'
import assert from 'node:assert/strict'
import {spawn} from 'node:child_process'
import {once} from 'node:events'
import {fileURLToPath} from 'node:url'
test('production server supports direct SPA navigation and real asset 404s',async t=>{
 const cwd=fileURLToPath(new URL('..',import.meta.url))
 const child=spawn(process.execPath,['scripts/serve-dist.cjs'],{cwd,env:{...process.env,PORT:'0'},stdio:['ignore','pipe','pipe']})
 t.after(()=>child.kill())
 const [data]=await once(child.stdout,'data')
 const port=String(data).match(/localhost:(\d+)/)?.[1]
 assert.ok(port,'preview reports its bound port')
 const base='http://127.0.0.1:'+port
 for(const route of ['/','/plan','/requests','/clients']){
  const response=await fetch(base+route);assert.equal(response.status,200)
  assert.match(await response.text(),/id="app"/)
 }
 assert.equal((await fetch(base+'/missing.js')).status,404)
})
