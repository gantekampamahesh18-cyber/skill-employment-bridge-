package com.skillbridge.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.*;
import java.util.regex.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties={
    "spring.datasource.url=jdbc:h2:mem:platformtest;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PlatformSecurityTests {
    @LocalServerPort int port;
    @org.springframework.beans.factory.annotation.Autowired
    com.skillbridge.backend.repository.YouthProfileRepository profiles;
    private final HttpClient client=HttpClient.newHttpClient();
    private HttpResponse<String> request(String method,String path,String token,String body) throws Exception {
        HttpRequest.Builder b=HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api"+path))
            .header("Content-Type","application/json")
            .method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body));
        if (token!=null) b.header("Authorization","Bearer "+token);
        return client.send(b.build(),HttpResponse.BodyHandlers.ofString());
    }
    private String field(String json,String key) {
        Matcher m=Pattern.compile("\""+key+"\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        assertTrue(m.find(),json); return m.group(1);
    }
    private String signup(String email,String role) throws Exception {
        var r=request("POST","/auth/signup",null,"{\"name\":\"Test User\",\"email\":\""+email+"\",\"password\":\"long-test-password\",\"role\":\""+role+"\"}");
        assertEquals(200,r.statusCode(),r.body()); return field(r.body(),"token");
    }

    private HttpResponse<byte[]> documentUpload(String method,String path,String token,String title,byte[] image) throws Exception {
        String boundary="SkillBridgeTestBoundary";
        var body=new java.io.ByteArrayOutputStream();
        for (var field:Map.of("type","CERTIFICATION","title",title,"issuer","College").entrySet()) {
            body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\""+field.getKey()+"\"\r\n\r\n"+field.getValue()+"\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        if (image!=null) {
            body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"image\"; filename=\"document.png\"\r\nContent-Type: image/png\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
            body.write(image); body.write("\r\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        body.write(("--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var req=HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api"+path))
            .header("Authorization","Bearer "+token).header("Content-Type","multipart/form-data; boundary="+boundary)
            .method(method,HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build();
        return client.send(req,HttpResponse.BodyHandlers.ofByteArray());
    }

    @Test void studentDocumentsArePrivateAndEditable() throws Exception {
        String owner=signup("documents@example.com","YOUTH");
        String other=signup("documents-other@example.com","YOUTH");
        String employer=signup("documents-employer@example.com","EMPLOYER");
        var bytes=new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(8,8,java.awt.image.BufferedImage.TYPE_INT_RGB),"png",bytes);
        assertEquals(400,documentUpload("POST","/platform/documents",owner,"Bad",new byte[]{1,2,3}).statusCode());
        var created=documentUpload("POST","/platform/documents",owner,"Certificate",bytes.toByteArray());
        assertEquals(200,created.statusCode(),new String(created.body()));
        var idMatcher=Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(new String(created.body()));
        assertTrue(idMatcher.find()); String id=idMatcher.group(1);
        assertTrue(request("GET","/platform/documents",owner,null).body().contains("Certificate"));
        assertEquals("[]",request("GET","/platform/documents",other,null).body());
        assertEquals(403,request("GET","/platform/documents",employer,null).statusCode());
        assertEquals(404,request("GET","/platform/documents/"+id+"/image",other,null).statusCode());
        assertEquals(401,request("GET","/platform/documents/"+id+"/image",null,null).statusCode());
        assertEquals(200,request("GET","/platform/documents/"+id+"/image",owner,null).statusCode());
        assertEquals(404,documentUpload("PUT","/platform/documents/"+id,other,"Changed",null).statusCode());
        var updated=documentUpload("PUT","/platform/documents/"+id,owner,"Updated certificate",null);
        assertEquals(200,updated.statusCode(),new String(updated.body()));
        assertTrue(request("GET","/platform/documents",owner,null).body().contains("Updated certificate"));
        assertEquals(404,request("DELETE","/platform/documents/"+id,other,null).statusCode());
        assertEquals(200,request("DELETE","/platform/documents/"+id,owner,null).statusCode());
        assertEquals("[]",request("GET","/platform/documents",owner,null).body());
    }

    @Test void catalogueFeedsRecommendationsAndSkillGapsWithoutPostedJobs() throws Exception {
        String youth=signup("pathways@example.com","YOUTH");
        String employer=signup("pathway-employer@example.com","EMPLOYER");
        var before=request("GET","/platform/opportunities/recommendations",youth,null);
        assertEquals(200,before.statusCode(),before.body());
        assertTrue(before.body().contains("VLSI Design Engineer"));
        assertTrue(before.body().contains("TNPSC Group I"));
        assertEquals(409,request("GET","/platform/opportunities/ece-vlsi/skill-gap",youth,null).statusCode());
        assertEquals(403,request("GET","/platform/opportunities/recommendations",employer,null).statusCode());
        assertEquals(200,request("PUT","/platform/profile",youth,
            "{\"fullName\":\"Pathway User\",\"age\":22,\"education\":\"Degree\",\"location\":\"Delhi\",\"skills\":[\"verilog\",\"Digital Electronics\"]}").statusCode());
        var gap=request("GET","/platform/opportunities/ece-vlsi/skill-gap",youth,null);
        assertEquals(200,gap.statusCode(),gap.body());
        assertTrue(gap.body().contains("\"matchPercentage\":50"));
        assertTrue(gap.body().contains("SystemVerilog"));
        assertEquals(404,request("GET","/platform/opportunities/unknown/skill-gap",youth,null).statusCode());
        assertEquals(403,request("GET","/platform/opportunities/ece-vlsi/skill-gap",employer,null).statusCode());
        var ranked=request("GET","/platform/opportunities/recommendations",youth,null);
        assertEquals(200,ranked.statusCode(),ranked.body());
        assertTrue(ranked.body().contains("\"matchPercentage\":50"));
    }
    @Test void unlinkedLegacyProfileDoesNotBlockNewPrivateProfile() throws Exception {
        var legacy=new com.skillbridge.backend.model.YouthProfile();
        legacy.setFullName("Legacy Owner"); legacy.setEmail("legacy@example.com"); legacy.setAge(25);
        legacy.setEducation("Degree"); legacy.setLocation("Original");
        profiles.saveAndFlush(legacy);
        String token=signup("legacy@example.com","YOUTH");
        assertFalse(request("GET","/platform/profile",token,null).body().contains("Legacy Owner"));
        var saved=request("PUT","/platform/profile",token,
            "{\"fullName\":\"New Private Profile\",\"age\":22,\"education\":\"Degree\",\"location\":\"New\",\"skills\":[]}");
        assertEquals(200,saved.statusCode(),saved.body());
        assertTrue(request("GET","/platform/profile",token,null).body().contains("New Private Profile"));
        assertEquals("Legacy Owner",profiles.findById(legacy.getId()).orElseThrow().getFullName());
    }
    @Test void privateProfilesAndApplications() throws Exception {
        String youth=signup("youth@example.com","YOUTH");
        String other=signup("other@example.com","YOUTH");
        String employer=signup("employer@example.com","EMPLOYER");
        String stranger=signup("stranger@example.com","EMPLOYER");
        assertEquals(401,request("GET","/platform/opportunities",null,null).statusCode());
        var catalogue=request("GET","/platform/opportunities",youth,null);
        assertEquals(200,catalogue.statusCode());
        assertTrue(catalogue.body().contains("Mechanical Design Engineer"));
        assertTrue(catalogue.body().contains("Railway Junior Engineer"));
        assertEquals(400,request("POST","/platform/assistant",youth,"{\"message\":\"\"}").statusCode());
        var guidance=request("POST","/platform/assistant",youth,"{\"message\":\"Explain RRB options\"}");
        assertEquals(200,guidance.statusCode());
        assertTrue(guidance.body().contains("Railway"));
        assertEquals(401,request("GET","/platform/profile",null,null).statusCode());
        assertEquals(403,request("GET","/youth",youth,null).statusCode());
        assertEquals(403,request("GET","/youth/1",employer,null).statusCode());
        assertEquals(200,request("PUT","/platform/profile",youth,
            "{\"fullName\":\"Private Person\",\"age\":22,\"education\":\"Degree\",\"location\":\"Delhi\",\"skills\":[\"Programming\"]}").statusCode());
        assertFalse(request("GET","/platform/profile",other,null).body().contains("Private Person"));
        assertEquals(403,request("GET","/platform/profile",employer,null).statusCode());
        var job=request("POST","/platform/jobs",employer,
            "{\"title\":\"Developer\",\"company\":\"Example\",\"location\":\"Delhi\",\"skills\":[\"Programming\"]}");
        assertEquals(200,job.statusCode(),job.body());
        Matcher id=Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(job.body()); assertTrue(id.find());
        String jobId=id.group(1);
        assertEquals(200,request("POST","/platform/applications/"+jobId,youth,null).statusCode());
        assertEquals(409,request("POST","/platform/applications/"+jobId,youth,null).statusCode());
        assertTrue(request("GET","/platform/applications",employer,null).body().contains("Private Person"));
        assertFalse(request("GET","/platform/applications",stranger,null).body().contains("Private Person"));
        assertTrue(request("GET","/platform/recommendations",youth,null).body().contains("Developer"));
        Matcher applicationId=Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(request("GET","/platform/applications",employer,null).body());
        assertTrue(applicationId.find());
        String application=applicationId.group(1);
        assertEquals(403,request("PUT","/platform/applications/"+application,stranger,"{\"status\":\"SHORTLISTED\"}").statusCode());
        assertEquals(200,request("PUT","/platform/applications/"+application,employer,"{\"status\":\"SHORTLISTED\"}").statusCode());
        assertTrue(request("GET","/platform/applications",youth,null).body().contains("SHORTLISTED"));
        assertEquals(200,request("PUT","/platform/resume",youth,"{\"summary\":\"Developer\",\"experience\":\"\",\"projects\":\"\"}").statusCode());
        assertFalse(request("GET","/platform/resume",other,null).body().contains("Developer"));
        assertEquals(200,request("POST","/platform/assessments",youth,"{\"skill\":\"Programming\",\"answers\":[0,1,0]}").statusCode());
        assertTrue(request("GET","/platform/assessment-results",youth,null).body().contains("\"score\":3"));
        assertEquals("[]",request("GET","/platform/assessment-results",other,null).body());
        assertTrue(request("GET","/platform/notices",youth,null).body().contains("SHORTLISTED"));
        var gap=request("GET","/platform/skill-gap/"+jobId,youth,null);
        assertEquals(200,gap.statusCode(),gap.body());
        assertTrue(gap.body().contains("\"matchPercentage\":100"));
        assertEquals(403,request("GET","/platform/skill-gap/"+jobId,employer,null).statusCode());
        assertEquals(200,request("PUT","/platform/profile",youth,
            "{\"fullName\":\"Updated Person\",\"age\":23,\"education\":\"Degree\",\"location\":\"Delhi\",\"skills\":[\"Programming\",\"Communication\"]}").statusCode());
        assertTrue(request("GET","/platform/profile",youth,null).body().contains("Updated Person"));
        assertEquals(403,request("POST","/platform/jobs",youth,"{}").statusCode());
        assertEquals(200,request("POST","/auth/login",null,"{\"email\":\"youth@example.com\",\"password\":\"long-test-password\"}").statusCode());
        assertEquals(401,request("POST","/auth/login",null,"{\"email\":\"youth@example.com\",\"password\":\"wrong\"}").statusCode());
        assertEquals(200,request("DELETE","/platform/profile",youth,null).statusCode());
        assertTrue(request("GET","/platform/applications",youth,null).body().contains("WITHDRAWN"));
        assertFalse(request("GET","/platform/applications",employer,null).body().contains("Updated Person"));
        assertEquals(200,request("POST","/auth/logout",youth,null).statusCode());
        assertEquals(401,request("GET","/platform/profile",youth,null).statusCode());
    }
}
