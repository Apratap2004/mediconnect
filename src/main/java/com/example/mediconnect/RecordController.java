package com.example.mediconnect;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class RecordController {
    private static final long MAX_BYTES = 3L * 1024 * 1024;
    private static final int MAX_FILES = 20;
    private final MedicalRecordRepository records;

    public RecordController(MedicalRecordRepository records) {
        this.records = records;
    }

    private void fill(Model model, Long patientId) {
        model.addAttribute("list", records.findByPatientIdOrderByIdDesc(patientId));
    }

    @GetMapping("/records")
    public String page(HttpSession session, Model model,
                       @RequestParam(required = false) String uploaded,
                       @RequestParam(required = false) String tooLarge) {
        fill(model, (Long) session.getAttribute("userId"));
        if (uploaded != null) model.addAttribute("success", "File uploaded successfully.");
        if (tooLarge != null) model.addAttribute("error", "File is too large. The limit is 3 MB.");
        return "records";
    }

    @PostMapping("/records")
    public String upload(@RequestParam("file") MultipartFile file,
                         @RequestParam(defaultValue = "") String description,
                         HttpSession session, Model model) throws IOException {
        Long patientId = (Long) session.getAttribute("userId");
        description = description.trim();
        String error = null;
        if (file.isEmpty()) error = "Please choose a file.";
        else if (file.getSize() > MAX_BYTES) error = "File is too large. The limit is 3 MB.";
        else if (description.length() > 200) error = "Description must be 200 characters or fewer.";
        else if (records.countByPatientId(patientId) >= MAX_FILES) error = "You can keep up to 20 files. Please delete one first.";

        byte[] bytes = null;
        String type = null;
        if (error == null) {
            bytes = file.getBytes();
            type = FileTypes.detect(bytes);
            if (type == null) error = "Only PDF, PNG and JPG files are allowed.";
        }
        if (error != null) {
            fill(model, patientId);
            model.addAttribute("error", error);
            return "records";
        }
        String name = FileTypes.safeBaseName(file.getOriginalFilename()) + "." + FileTypes.extension(type);
        records.save(new MedicalRecord(patientId, description, name, type, bytes.length, LocalDate.now(), bytes));
        return "redirect:/records?uploaded=1";
    }

    @GetMapping("/records/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id, HttpSession session) {
        Long patientId = (Long) session.getAttribute("userId");
        MedicalRecord r = records.findById(id).orElse(null);
        if (r == null || !r.getPatientId().equals(patientId)) {
            return ResponseEntity.<byte[]>notFound().build();
        }
        return FileTypes.download(r);
    }

    @PostMapping("/records/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        Long patientId = (Long) session.getAttribute("userId");
        MedicalRecord r = records.findById(id).orElse(null);
        if (r != null && r.getPatientId().equals(patientId)) {
            records.delete(r);
        }
        return "redirect:/records";
    }
}
