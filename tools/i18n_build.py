import json,re,os
HERE=os.path.dirname(os.path.abspath(__file__))
LANGS=['en','de','es','fr','it','pt','uk']
NAMES={'pl':'Polski','en':'English','de':'Deutsch','es':'Español','fr':'Français','it':'Italiano','pt':'Português','uk':'Українська'}
D={}
for line in open(os.path.join(HERE,'i18n_src.txt'),encoding='utf-8').read().split('\n'):
    if not line.strip(): continue
    parts=line.split('|')
    assert len(parts)==8,(len(parts),line[:60])
    if parts[0].endswith('(label)'): continue
    D[parts[0]]=parts[1:]
code='/*I18N_BEGIN*/\n'+"const LANGS=['pl',"+','.join(f"'{l}'" for l in LANGS)+"];const LANG_NAMES="+json.dumps(NAMES,ensure_ascii=False)+";\nconst I18N="+json.dumps(D,ensure_ascii=False,separators=(',',':'))+""";
let LANG=(()=>{if(/promo/.test(location.search))return'pl';const q=new URLSearchParams(location.search).get('lang');if(q&&LANGS.includes(q))return q;let st=null;try{st=localStorage.getItem('fc_lang')}catch(e){}if(st&&LANGS.includes(st))return st;const L=(navigator.languages&&navigator.languages.length?navigator.languages:[navigator.language||'en']);for(const l of L){const b=String(l).toLowerCase().split(/[-_]/)[0];if(LANGS.includes(b))return b}return'en'})();
document.documentElement.lang=LANG;
function T(s){if(LANG==='pl'||s==null)return s;const r=I18N[s];if(!r)return s;return r[LANGS.indexOf(LANG)-1]||r[0]}
function translateDOM(root){if(LANG==='pl')return;const w=document.createTreeWalker(root,NodeFilter.SHOW_TEXT);const ns=[];while(w.nextNode())ns.push(w.currentNode);ns.forEach(n=>{const t=n.nodeValue.trim();if(!t)return;const r=T(t);if(r!==t)n.nodeValue=n.nodeValue.replace(t,r)});root.querySelectorAll('[title]').forEach(e=>e.title=T(e.title))}
/*I18N_END*/"""
p=os.path.join(HERE,'..','index.html');s=open(p,encoding='utf-8').read()
if '/*I18N_BEGIN*/' in s: s=re.sub(r'/\*I18N_BEGIN\*/.*?/\*I18N_END\*/',lambda m:code,s,flags=re.S)
else: s=s.replace('/*I18N_DICT*/',code)
open(p,'w',encoding='utf-8').write(s)
print(len(D),'keys')
