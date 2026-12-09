package com.example.recommendation;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecommendationController {
    private static final List<Opportunity> OPPORTUNITIES = List.of(
        new Opportunity("course-python", "Python for Everybody", "University of Michigan", "Course", "Build a strong programming foundation with hands-on exercises and practical projects.", List.of("Python", "Programming", "Data"), "Beginner", "Self-paced", "blue"),
        new Opportunity("project-campus", "Campus Sustainability Dashboard", "Open Student Projects", "Project", "Create a data dashboard that helps your campus track energy and waste.", List.of("JavaScript", "Data", "Design"), "Intermediate", "4 weeks", "mint"),
        new Opportunity("skill-cloud", "Cloud Computing Foundations", "AWS Skill Builder", "Skill", "Learn cloud concepts, core services, and the language used by cloud teams.", List.of("Cloud", "DevOps", "Networking"), "Beginner", "6 hours", "lavender"),
        new Opportunity("hack-ai", "Student AI for Good Hackathon", "Code for Change", "Hackathon", "Team up to prototype an AI idea that solves a real community challenge.", List.of("AI", "Python", "Teamwork"), "All levels", "Dec 14", "peach"),
        new Opportunity("intern-data", "Data Analyst Intern", "Northstar Labs", "Internship", "Support a small analytics team with research, dashboards, and clear data stories.", List.of("Data", "SQL", "Communication"), "Student", "Apply by Dec 20", "blue"),
        new Opportunity("course-java", "Java Programming: A Hands-on Introduction", "LearnLab", "Course", "Practice object-oriented programming by building small Java applications.", List.of("Java", "Programming", "Problem solving"), "Beginner", "Self-paced", "peach"),
        new Opportunity("project-access", "Accessible Study Planner", "Open Student Projects", "Project", "Design and build a planner that makes study routines easier for everyone.", List.of("Java", "Design", "Accessibility"), "Intermediate", "3 weeks", "lavender"),
        new Opportunity("skill-ux", "User Research Essentials", "Interaction Design Foundation", "Skill", "Learn to interview users, identify needs, and turn findings into useful product ideas.", List.of("Design", "Research", "Communication"), "Beginner", "5 hours", "mint"),
        new Opportunity("hack-build", "Build for Education Weekend", "Hack the Future", "Hackathon", "A friendly weekend challenge to make learning more engaging with technology.", List.of("JavaScript", "Design", "Teamwork"), "All levels", "Jan 11", "blue"),
        new Opportunity("intern-java", "Software Engineering Intern", "Brightpath", "Internship", "Work with engineers on Java services, code reviews, and reliable web features.", List.of("Java", "Programming", "Teamwork"), "Student", "Apply by Jan 05", "peach"),
        new Opportunity("course-data", "Data Analysis with SQL", "DataCamp", "Course", "Query, clean, and explore datasets to answer practical questions.", List.of("SQL", "Data", "Problem solving"), "Beginner", "Self-paced", "lavender"),
        new Opportunity("project-robot", "Smart Room Energy Monitor", "Open Student Projects", "Project", "Prototype a sensor-based tool that helps reduce wasted electricity.", List.of("IoT", "Python", "Cloud"), "Advanced", "6 weeks", "mint")
    );
    private static final List<String> ALL_SKILLS = OPPORTUNITIES.stream().flatMap(o -> o.skills().stream()).distinct().sorted().toList();
    private final AtomicReference<Set<String>> interests = new AtomicReference<>(new LinkedHashSet<>(List.of("Java", "Python", "Data", "AI")));
    private final AtomicReference<Set<String>> preferredTypes = new AtomicReference<>(new LinkedHashSet<>(List.of("Course", "Project", "Internship", "Hackathon", "Skill")));
    private final Map<String, Integer> feedback = new ConcurrentHashMap<>();
    private final Map<String, String> feedbackState = new ConcurrentHashMap<>();
    private final AtomicReference<Integer> skillWeight = new AtomicReference<>(65);

    @GetMapping("/")
    public String home(@RequestParam(required = false) String type, Model model) {
        List<Map<String, Object>> recommendations = OPPORTUNITIES.stream()
            .filter(o -> preferredTypes.get().contains(o.type()))
            .filter(o -> type == null || type.isBlank() || type.equals("All") || type.equals(o.type()))
            .map(o -> {
                int matched = (int)o.skills().stream().filter(interests.get()::contains).count();
                int base = o.skills().isEmpty() ? 0 : (int)Math.round(100.0 * matched / o.skills().size());
                int learned = feedback.getOrDefault(o.type(), 0);
                int score = Math.max(35, Math.min(99, (int)Math.round(base * skillWeight.get() / 100.0 + 35 + learned)));
                Map<String,Object> row = new HashMap<>(); row.put("opportunity", o); row.put("score", score); row.put("matched", matched); row.put("reaction", feedbackState.getOrDefault(o.id(), "")); return row;
            }).sorted((a,b) -> Integer.compare((int)b.get("score"), (int)a.get("score"))).toList();
        model.addAttribute("recommendations", recommendations);
        model.addAttribute("types", List.of("All", "Course", "Project", "Skill", "Hackathon", "Internship"));
        model.addAttribute("activeType", type == null ? "All" : type);
        model.addAttribute("interestCount", interests.get().size());
        model.addAttribute("total", OPPORTUNITIES.size());
        model.addAttribute("feedbackCount", feedbackState.size());
        return "index";
    }

    @GetMapping("/preferences")
    public String preferences(Model model) {
        model.addAttribute("skills", ALL_SKILLS);
        model.addAttribute("selected", interests.get());
        model.addAttribute("types", List.of("Course", "Project", "Skill", "Hackathon", "Internship"));
        model.addAttribute("selectedTypes", preferredTypes.get());
        return "preferences";
    }

    @PostMapping("/preferences")
    public String savePreferences(@RequestParam(required = false) List<String> skills,
                                  @RequestParam(required = false) List<String> types,
                                  RedirectAttributes flash) {
        interests.set(new LinkedHashSet<>(skills == null ? List.of() : skills));
        preferredTypes.set(new LinkedHashSet<>(types == null ? List.of() : types));
        flash.addFlashAttribute("saved", true);
        return "redirect:/preferences";
    }

    @PostMapping("/feedback/{id}")
    public String feedback(@PathVariable String id, @RequestParam String reaction, RedirectAttributes flash) {
        OPPORTUNITIES.stream().filter(o -> o.id().equals(id)).findFirst().ifPresent(o -> {
            String previous = feedbackState.get(o.id());
            if (previous != null) feedback.compute(o.type(), (k,v) -> (v == null ? 0 : v) - (previous.equals("like") ? 5 : previous.equals("dislike") ? -5 : 0));
            String next = reaction.equals("like") ? "like" : "dislike";
            feedback.compute(o.type(), (k,v) -> (v == null ? 0 : v) + (next.equals("like") ? 5 : -5));
            feedbackState.put(o.id(), next);
        });
        flash.addFlashAttribute("feedbackSaved", true);
        return "redirect:/";
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        Map<String, Long> counts = new LinkedHashMap<>();
        List.of("Course", "Project", "Skill", "Hackathon", "Internship").forEach(t -> counts.put(t, OPPORTUNITIES.stream().filter(o -> o.type().equals(t)).count()));
        model.addAttribute("counts", counts); model.addAttribute("total", OPPORTUNITIES.size());
        model.addAttribute("feedbackCount", feedbackState.size()); model.addAttribute("weight", skillWeight.get());
        model.addAttribute("learnedWeights", feedback);
        return "admin";
    }

    @PostMapping("/admin")
    public String saveSettings(@RequestParam(defaultValue = "65") int weight, RedirectAttributes flash) {
        skillWeight.set(Math.max(40, Math.min(90, weight)));
        flash.addFlashAttribute("settingsSaved", true);
        return "redirect:/admin";
    }
}
