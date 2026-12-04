package guru.springframework.sfgpetclinic.ui.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    @GetMapping({ "", "/", "index", "index.html" })
    public String index() {
        return "index";
    }

    @GetMapping({ "/oups" })
    public String ooopsHandler() {
        return "notimplemented";
    }

}
