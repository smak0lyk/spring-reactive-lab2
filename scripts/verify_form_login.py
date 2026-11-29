import urllib.request, urllib.error, urllib.parse, http.cookiejar, json, os
base=os.environ.get('TEST_BASE_URL','http://localhost:8080')
class NoRedirect(urllib.request.HTTPRedirectHandler):
 def redirect_request(self,*args,**kwargs): return None
class Session:
 def __init__(self):
  self.opener=urllib.request.build_opener(urllib.request.ProxyHandler({}),urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()),NoRedirect())
 def request(self,path,data=None,accept='text/html'):
  body=None if data is None else urllib.parse.urlencode(data).encode()
  req=urllib.request.Request(base+path,data=body,headers={'Accept':accept})
  try:return self.opener.open(req,timeout=15)
  except urllib.error.HTTPError as e:return e
log=[]
def check(name,actual,expected):
 assert actual==expected,(name,actual,expected)
 log.append({'check':name,'actual':actual,'expected':expected})
s=Session();r=s.request('/admin');check('Anonymous browser redirected to login',r.code,302)
assert r.headers['Location'].endswith('/login')
check('Login form renders',s.request('/login').code,200)
for username,password,admin in [('1111','1111',200),('2222','2222',403)]:
 s=Session();r=s.request('/login',{'username':username,'password':password})
 check(username+' form login',r.code,302)
 check(username+' session /users',s.request('/users').code,200)
 check(username+' session /admin',s.request('/admin').code,admin)
 check(username+' logout',s.request('/logout',{}).code,302)
 check(username+' old session no longer authorized',s.request('/users',accept='application/json').code,401)
s=Session();r=s.request('/login',{'username':'1111','password':'bad'})
check('Wrong form password redirects to login error',r.code,302)
assert 'error' in r.headers['Location']
check('Failed form login has no authorized session',s.request('/admin',accept='application/json').code,401)
print(json.dumps(log,ensure_ascii=False,indent=2))
