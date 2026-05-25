package com.sict.streaming_service;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class StreamingController {
  @GetMapping("/myread")
  public String home() {
    return "index";
  }

  @GetMapping("/movie.html")
    public String getMoviePage(@RequestParam String title, Model model) {
        model.addAttribute("title", title);
        return "movie";  // resolves to templates/movie.html
    }

}

