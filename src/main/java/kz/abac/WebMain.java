package kz.abac;
import com.sun.net.httpserver.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import kz.abac.audit.AuditRecord;
import kz.abac.repo.SqliteAuditRepository;

public final class WebMain {
 public static void main(String[] args) throws Exception {
  PolicyEngine engine = new PolicyEngine(PolicyLoader.load(Path.of("policies.json")));
  Files.createDirectories(Path.of("output"));
  var db = new SqliteAuditRepository("jdbc:sqlite:output/web-audit.db");
  var server = HttpServer.create(new InetSocketAddress("127.0.0.1",8080),0);
  server.createContext("/", x -> {
   try {
    if (!x.getRequestURI().getPath().equals("/")) { x.sendResponseHeaders(404,-1); return; }
    String result="";
    if ("POST".equals(x.getRequestMethod())) {
     var b=AttributeContext.builder();
     for(String pair:new String(x.getRequestBody().readNBytes(8192),StandardCharsets.UTF_8).split("&")){
      String[] kv=pair.split("=",2);
      if(kv.length==2 && Set.of("role","device","location","action","time").contains(kv[0])) b.attribute(kv[0],URLDecoder.decode(kv[1],StandardCharsets.UTF_8));
     }
     var ctx=b.build(); var d=engine.evaluate(ctx);
     db.save(new AuditRecord(null,Instant.now(),ctx.attributes(),d.effect(),d.policyId(),d.reason()));
     result="<h2 class='"+(d.isPermit()?"permit":"deny")+"'>"+esc(d.toString())+"</h2>";
    } else if (!"GET".equals(x.getRequestMethod())) { x.sendResponseHeaders(405,-1); return; }
    var rows=new StringBuilder(); var records=db.findAll();
    for(int i=records.size()-1;i>=Math.max(0,records.size()-30);i--){
     var r=records.get(i); rows.append("<tr><td>"+r.id()+"</td><td>"+esc(r.role())+"</td><td>"+esc(r.action())+"</td><td>"+r.effect()+"</td><td>"+esc(r.reason())+"</td></tr>");
    }
    String html="""
    <!doctype html><html lang="kk"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>ABAC | Hospital Security</title>
    <style>body{margin:0;background:#eef3f8;color:#172b43;font:16px system-ui}header{background:#153652;color:white;padding:24px 5%}main{max-width:1050px;margin:30px auto;padding:0 18px}section{background:white;padding:24px;border-radius:16px;margin:20px 0;box-shadow:0 4px 20px #16365212}form{display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:16px}label{display:grid;gap:8px}select,input,button{padding:12px;border:1px solid #cbd5e1;border-radius:8px;font:inherit}button{background:#087f83;color:white;cursor:pointer}table{width:100%;border-collapse:collapse}td,th{text-align:left;padding:10px;border-bottom:1px solid #ddd}.permit{color:#087a46}.deny{color:#b42318}</style>
    <header><strong>ABAC / Hospital Security</strong><p>Атрибуттар арқылы қолжетімділікті басқару</p></header><main>
    <section><h2>Сұранысты тексеру</h2><form method="post">
    <label>Рөл<select name="role"><option>doctor</option><option>admin</option><option>intern</option><option>nurse</option></select></label>
    <label>Құрылғы<select name="device"><option>corporate</option><option>personal</option><option>unknown</option></select></label>
    <label>Орын<select name="location"><option>office</option><option>home</option><option>unknown</option></select></label>
    <label>Әрекет<select name="action"><option>read</option><option>write</option><option>delete</option></select></label>
    <label>Уақыт<input type="time" name="time" value="10:00" required></label><button>Тексеру</button></form>
    """+result+"</section><section><h2>Аудит журналы — "+records.size()+" сұраныс</h2><div style='overflow:auto'><table><tr><th>ID</th><th>Рөл</th><th>Әрекет</th><th>Шешім</th><th>Себеп</th></tr>"+rows+"</table></div></section></main></html>";
    byte[] bytes=html.getBytes(StandardCharsets.UTF_8); x.getResponseHeaders().set("Content-Type","text/html; charset=UTF-8"); x.sendResponseHeaders(200,bytes.length); x.getResponseBody().write(bytes);
   } catch(Exception e){ x.sendResponseHeaders(500,-1); e.printStackTrace(); } finally {x.close();}
  });
  Runtime.getRuntime().addShutdownHook(new Thread(()->{server.stop(0);db.close();}));
  server.start(); System.out.println("ABAC website: http://localhost:8080");
 }
 private static String esc(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}
}
