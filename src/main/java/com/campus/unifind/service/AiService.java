package com.campus.unifind.service;

import com.campus.unifind.model.Item;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.*;

@Service
public class AiService {
 private final RestClient client; private final ObjectMapper mapper=new ObjectMapper(); private final String model;
 private static final List<String> CATEGORIES=List.of("Electronics","Accessories","Cards & IDs","Clothing","Books & Notes","Keys","Bags","Other");
 public AiService(@Value("${app.ollama.url}") String url,@Value("${app.ollama.model}") String model){HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();JdkClientHttpRequestFactory factory=new JdkClientHttpRequestFactory(http);factory.setReadTimeout(Duration.ofSeconds(18));this.client=RestClient.builder().baseUrl(url).requestFactory(factory).build();this.model=model;}
 public record Analysis(String category,String summary,boolean aiPowered){}
 public Analysis analyze(String title,String description){
  try {
   String prompt="Analyze this campus lost or found report. Return ONLY JSON with category (one of "+String.join(", ",CATEGORIES)+") and summary (one concise sentence describing distinguishing attributes). Do not invent details. Report: "+title+". "+description;
   Map<?,?> req=Map.of("model",model,"prompt",prompt,"stream",false,"format","json","options",Map.of("temperature",0.1));
   String raw=client.post().uri("/api/generate").contentType(MediaType.APPLICATION_JSON).body(req).retrieve().body(String.class);
   JsonNode outer=mapper.readTree(raw); JsonNode answer=mapper.readTree(outer.path("response").asText());
   String category=answer.path("category").asText("Other"); if(!CATEGORIES.contains(category))category="Other";
   String summary=answer.path("summary").asText("Campus item reported for matching.");
   return new Analysis(category,summary,true);
  } catch(Exception ignored){return new Analysis(detectCategory(title+" "+description),"Local matching uses the item details, category, place and date.",false);}
 }
 public record Match(Item item,int score,String explanation){}
 public List<Match> matches(Item current,List<Item> all){
  List<Match> out=new ArrayList<>(); Set<String> words=terms(current.getTitle()+" "+current.getDescription());
  for(Item other:all){if(other.getId().equals(current.getId())||other.getType().equals(current.getType())||!other.getStatus().equals("OPEN"))continue;
   Set<String> otherWords=terms(other.getTitle()+" "+other.getDescription()); Set<String> common=new HashSet<>(words);common.retainAll(otherWords);
   double overlap=common.isEmpty()?0:(double)common.size()/Math.max(1,Math.min(words.size(),otherWords.size()));
   double score=overlap*58+(current.getCategory().equalsIgnoreCase(other.getCategory())?18:0)+(current.getLocation().equalsIgnoreCase(other.getLocation())?12:0);
   long days=Math.abs(java.time.temporal.ChronoUnit.DAYS.between(current.getIncidentDate(),other.getIncidentDate())); score+=Math.max(0,12-days*1.2);
   int pct=(int)Math.min(98,Math.round(score)); if(pct<24)continue;
   List<String> why=new ArrayList<>(); if(!common.isEmpty())why.add("shared details: "+String.join(", ",common.stream().limit(3).toList())); if(current.getCategory().equalsIgnoreCase(other.getCategory()))why.add("same category"); if(current.getLocation().equalsIgnoreCase(other.getLocation()))why.add("same campus location"); if(days<=3)why.add("reported within "+days+" days");
   out.add(new Match(other,pct,why.isEmpty()?"Similar description and report timing":String.join(" · ",why)));
  }
  out.sort(Comparator.comparingInt(Match::score).reversed()); List<Match> shortlist=out.stream().limit(10).toList(); return semanticRerank(current,shortlist);
 }
 private List<Match> semanticRerank(Item current,List<Match> shortlist){
  if(shortlist.isEmpty())return shortlist;
  try{
   StringBuilder candidates=new StringBuilder();for(Match m:shortlist)candidates.append("\nID ").append(m.item().getId()).append(" | ").append(m.item().getType()).append(" | ").append(m.item().getTitle()).append(" | ").append(m.item().getCategory()).append(" | ").append(m.item().getLocation()).append(" | ").append(m.item().getIncidentDate()).append(" | ").append(m.item().getDescription());
   String prompt="You match campus lost and found reports. A lost report can match a found report. Compare meaning, distinctive attributes, category, place and time. Return ONLY JSON: {\"matches\":[{\"id\":number,\"score\":integer_0_to_100,\"reason\":short_string}]}. Score likelihood that these are the same physical item; penalize contradictory details. Give reasons using only supplied details. Current report: "+current.getType()+" | "+current.getTitle()+" | "+current.getCategory()+" | "+current.getLocation()+" | "+current.getIncidentDate()+" | "+current.getDescription()+"\nCandidates:"+candidates;
   String raw=client.post().uri("/api/generate").contentType(MediaType.APPLICATION_JSON).body(Map.of("model",model,"prompt",prompt,"stream",false,"format","json","options",Map.of("temperature",0.1))).retrieve().body(String.class);
   JsonNode list=mapper.readTree(mapper.readTree(raw).path("response").asText()).path("matches");Map<Long,Match> base=new HashMap<>();for(Match m:shortlist)base.put(m.item().getId(),m);List<Match> refined=new ArrayList<>();
   for(JsonNode n:list){long id=n.path("id").asLong(-1);Match m=base.get(id);if(m==null)continue;int score=Math.max(0,Math.min(100,n.path("score").asInt(m.score())));String reason=n.path("reason").asText(m.explanation());refined.add(new Match(m.item(),score,reason));}
   if(refined.isEmpty())return shortlist;refined.sort(Comparator.comparingInt(Match::score).reversed());return refined.stream().filter(m->m.score()>=24).limit(5).toList();
  }catch(Exception ignored){return shortlist.stream().limit(5).toList();}
 }
 private Set<String> terms(String text){Set<String>s=new HashSet<>();for(String w:text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))if(w.length()>2&&!Set.of("the","and","for","with","was","has","this","that","from","item","lost","found","near","into","its").contains(w))s.add(w);return s;}
 private String detectCategory(String text){String s=text.toLowerCase(Locale.ROOT); if(s.matches(".*(phone|laptop|headphone|earbud|charger|tablet|camera).*"))return "Electronics"; if(s.matches(".*(wallet|id card|student card|card|license).*"))return "Cards & IDs"; if(s.matches(".*(key|keys|keychain).*"))return "Keys"; if(s.matches(".*(backpack|bag|purse|tote).*"))return "Bags"; if(s.matches(".*(book|notebook|textbook|notes).*"))return "Books & Notes"; if(s.matches(".*(jacket|hoodie|shirt|coat|sweater).*"))return "Clothing"; if(s.matches(".*(watch|ring|bracelet|glasses|umbrella|bottle|flask|thermos|water bottle).*"))return "Accessories"; return "Other";}
}
