package com.skillbridge.backend.controller;

import com.skillbridge.backend.model.*;
import jakarta.persistence.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;

@RestController @RequestMapping("/api/platform/documents") @Transactional
public class StudentDocumentController {
    private static final int MAX_BYTES=3*1024*1024;
    @PersistenceContext private EntityManager em;
    private ResponseStatusException bad(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST,message); }
    private Long owner(HttpServletRequest request) {
        Account a=(Account)request.getAttribute("account");
        if (!"YOUTH".equals(a.role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return a.id;
    }
    private StudentDocument owned(HttpServletRequest request,Long id) {
        Long accountId=owner(request);
        StudentDocument d=em.find(StudentDocument.class,id);
        if (d==null || !accountId.equals(d.accountId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return d;
    }
    public record Metadata(Long id,String type,String title,String issuer,Integer year,String notes,long updatedAt) {}
    private Metadata metadata(StudentDocument d) {
        return new Metadata(d.id,d.type,d.title,d.issuer,d.year,d.notes,d.updatedAt);
    }
    @GetMapping public List<Metadata> list(HttpServletRequest request) {
        return em.createQuery("select new com.skillbridge.backend.controller.StudentDocumentController$Metadata(d.id,d.type,d.title,d.issuer,d.year,d.notes,d.updatedAt) from StudentDocument d where d.accountId=:a order by d.updatedAt desc",Metadata.class)
            .setParameter("a",owner(request)).getResultList();
    }
    private void fields(StudentDocument d,String type,String title,String issuer,Integer year,String notes) {
        if (!Set.of("CERTIFICATION","MEMO").contains(Objects.toString(type,""))) throw bad("Choose certification or memo.");
        if (title==null || title.isBlank() || title.length()>160) throw bad("Enter a title of up to 160 characters.");
        if (Objects.toString(issuer,"").length()>160 || Objects.toString(notes,"").length()>1000) throw bad("Document details are too long.");
        if (year!=null && (year<1900 || year>2100)) throw bad("Enter a valid year.");
        d.type=type; d.title=title.trim(); d.issuer=Objects.toString(issuer,"").trim(); d.year=year;
        d.notes=Objects.toString(notes,"").trim(); d.updatedAt=System.currentTimeMillis();
    }
    private void image(StudentDocument d,MultipartFile file) {
        if (file==null || file.isEmpty() || file.getSize()>MAX_BYTES) throw bad("Upload a PNG or JPEG image up to 3 MB.");
        try (InputStream stream=file.getInputStream(); ImageInputStream input=ImageIO.createImageInputStream(stream)) {
            if (input==null) throw bad("Invalid image.");
            Iterator<ImageReader> readers=ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw bad("Upload a PNG or JPEG image.");
            ImageReader reader=readers.next();
            try {
                String format=reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!Set.of("png","jpeg","jpg").contains(format)) throw bad("Upload a PNG or JPEG image.");
                reader.setInput(input,true,true);
                int width=reader.getWidth(0), height=reader.getHeight(0);
                if (width<=0 || height<=0 || (long)width*height>12_000_000) throw bad("Image dimensions are too large.");
                BufferedImage decoded=reader.read(0);
                String outputFormat=format.equals("png")?"png":"jpeg";
                BufferedImage clean=new BufferedImage(width,height,outputFormat.equals("png")?BufferedImage.TYPE_INT_ARGB:BufferedImage.TYPE_INT_RGB);
                var graphics=clean.createGraphics();
                try { graphics.setColor(java.awt.Color.WHITE); graphics.fillRect(0,0,width,height); graphics.drawImage(decoded,0,0,null); }
                finally { graphics.dispose(); }
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                if (!ImageIO.write(clean,outputFormat,bytes) || bytes.size()>MAX_BYTES) throw bad("Processed image exceeds 3 MB.");
                d.image=bytes.toByteArray(); d.imageType="image/"+outputFormat;
            } finally { reader.dispose(); }
        } catch (IOException | RuntimeException e) {
            if (e instanceof ResponseStatusException status) throw status;
            throw bad("Unable to read this image.");
        }
    }
    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public Metadata create(HttpServletRequest request,@RequestParam String type,@RequestParam String title,
            @RequestParam(required=false) String issuer,@RequestParam(required=false) Integer year,
            @RequestParam(required=false) String notes,@RequestParam MultipartFile image) {
        StudentDocument d=new StudentDocument(); d.accountId=owner(request);
        fields(d,type,title,issuer,year,notes); image(d,image); em.persist(d); return metadata(d);
    }
    @PutMapping(value="/{id}",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public Metadata update(HttpServletRequest request,@PathVariable Long id,@RequestParam String type,@RequestParam String title,
            @RequestParam(required=false) String issuer,@RequestParam(required=false) Integer year,
            @RequestParam(required=false) String notes,@RequestParam(required=false) MultipartFile image) {
        StudentDocument d=owned(request,id); fields(d,type,title,issuer,year,notes);
        if (image!=null && !image.isEmpty()) image(d,image);
        return metadata(d);
    }
    @GetMapping("/{id}/image") public ResponseEntity<byte[]> view(HttpServletRequest request,@PathVariable Long id) {
        StudentDocument d=owned(request,id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header("X-Content-Type-Options","nosniff")
            .contentType(MediaType.parseMediaType(d.imageType)).body(d.image);
    }
    @DeleteMapping("/{id}") public void delete(HttpServletRequest request,@PathVariable Long id) { em.remove(owned(request,id)); }
}
