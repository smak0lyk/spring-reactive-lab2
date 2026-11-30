const http = require('node:http')
const https = require('node:https')
const fs = require('node:fs')
const path = require('node:path')
const root = path.resolve(__dirname, '../dist')
const target = new URL(process.env.API_TARGET || 'http://127.0.0.1:8080')
const types={'.html':'text/html; charset=utf-8','.js':'text/javascript; charset=utf-8','.css':'text/css; charset=utf-8','.svg':'image/svg+xml','.png':'image/png','.ico':'image/x-icon','.jpg':'image/jpeg','.json':'application/json'}
const server=http.createServer((req,res)=>{
  const url=new URL(req.url,'http://localhost')
  if(url.pathname==='/api'||url.pathname.startsWith('/api/')){
    const transport=target.protocol==='https:'?https:http
    const destination=new URL(target);destination.pathname=url.pathname;destination.search=url.search
    const upstream=transport.request(destination,{method:req.method,headers:{...req.headers,host:target.host}},response=>{res.writeHead(response.statusCode,response.headers);response.pipe(res)})
    upstream.setTimeout(12000,()=>upstream.destroy())
    upstream.on('error',()=>{if(!res.headersSent)res.writeHead(502,{'Content-Type':'application/problem+json'});res.end(JSON.stringify({detail:'Сервер API недоступний'}))})
    req.pipe(upstream);return
  }
  if(!['GET','HEAD'].includes(req.method)){res.writeHead(405);res.end();return}
  let pathname
  try{pathname=decodeURIComponent(url.pathname)}catch{res.writeHead(400);res.end();return}
  let filename=path.resolve(root,'.'+pathname)
  if(filename!==root&&!filename.startsWith(root+path.sep)){res.writeHead(403);res.end();return}
  if(!fs.existsSync(filename)||!fs.statSync(filename).isFile()){
    if(path.extname(pathname)){res.writeHead(404);res.end('Not found');return}
    filename=path.join(root,'index.html')
  }
  if(!fs.existsSync(filename)){res.writeHead(503);res.end('Run npm run build first.');return}
  res.writeHead(200,{'Content-Type':types[path.extname(filename)]||'application/octet-stream','Cache-Control':path.extname(filename)==='.html'?'no-cache':'public, max-age=3600'})
  if(req.method==='HEAD'){res.end();return}fs.createReadStream(filename).pipe(res)
})
const port=Number(process.env.PORT || 4173)
server.listen(port,'0.0.0.0',()=>console.log(`ДімСервіс running at http://localhost:${server.address().port}`))
