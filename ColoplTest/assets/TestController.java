package jp.colopl.smartphone.web;

import javax.servlet.http.HttpServletRequest;
import jp.colopl.web.WebUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class TestController {

	@RequestMapping(value = "/smartphone/api/test/http/get", method = RequestMethod.GET)
	public ModelAndView get(@RequestParam(required = false) final String param1,
			@RequestParam(required = false) final String param2, @RequestParam(required = false) final String param3) {
		final ModelAndView mav = new ModelAndView();
		mav.addObject("val", param1 + "<>" + param2 + "<>" + param3);
		mav.setViewName("smartphone/api/test");
		return mav;
	}

	@RequestMapping(value = "/smartphone/api/test/http/post", method = RequestMethod.POST)
	public ModelAndView post(@RequestParam(required = false) final String param1,
			@RequestParam(required = false) final String param2, @RequestParam(required = false) final String param3) {
		final ModelAndView mav = new ModelAndView();
		mav.addObject("val", param1 + "<>" + param2 + "<>" + param3);
		mav.setViewName("smartphone/api/test");
		return mav;
	}

	@RequestMapping(value = "/smartphone/api/test/http/cookie")
	public ModelAndView cookie(final HttpServletRequest request) {
		final ModelAndView mav = new ModelAndView();
		mav.addObject("val", WebUtil.getCookieValue(request, "test"));
		mav.setViewName("smartphone/api/test");
		return mav;
	}

	@RequestMapping(value = "/smartphone/api/test/http/proto")
	public ModelAndView test(final HttpServletRequest request) {
		final ModelAndView mav = new ModelAndView();
		mav.addObject("val",  (request.getHeader("X-Forwarded-Proto") == null) ? "http" : "https");
		mav.setViewName("smartphone/api/test");
		return mav;
	}
}
