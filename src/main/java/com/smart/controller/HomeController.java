package com.smart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.smart.dao.UserRepository;
import com.smart.entities.Contact;
import com.smart.entities.User;
import com.smart.helper.Message;

import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

@Controller
public class HomeController {
	/*
	@Autowired
	private UserRepository userRepository;
	
	@GetMapping("/test")
	@ResponseBody
	public String test()
	{
		User user = new User();
		user.setName("Rishabh Rawat");
		user.setEmail("rishabh@dev.io");
		
		Contact contact = new Contact();
		user.getContacts().add(contact);
		
		userRepository.save(user);
		return "Working";
	}
	*/
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	
	@RequestMapping("/")
	public String home(Model model)
	{
		model.addAttribute("title","Home - Smart Contact Manager");
		return "home";
	}
	@RequestMapping("/about")
	public String about(Model model)
	{
		model.addAttribute("title","About - Smart Contact Manager");
		return "about";
	}
	@RequestMapping("/signup")
	public String signup(Model model)
	{
		model.addAttribute("title","Register - Smart Contact Manager");
		model.addAttribute("user",new User());
		return "signup";
	}
	
	//handler for registering user
	@PostMapping("/do_register")
	public String registerUser(@Valid @ModelAttribute("user") User user, BindingResult result1,@RequestParam(value= "agreement", defaultValue ="false") boolean agreement, Model model,HttpSession session)
	{
		try
		{
			if(!agreement) {
				System.out.println("you have not agreed terms and conditions");
				throw new Exception("you have not agreed terms and conditions");
			}
			if(result1.hasErrors())
			{	
				System.out.println("eroor : "+result1.toString());
				model.addAttribute("user", user);
				return "signup";
			}
			user.setRole("ROLE_USER");
			user.setEnabled(true);
			user.setImageUrl("default.png");
			
			// adding the password
			user.setPassword(passwordEncoder.encode(user.getPassword()));
			
			System.out.println("Agreement " + agreement);
			System.out.println("USER "+user);
			
			User result = this.userRepository.save(user);
			model.addAttribute("user", new User());  
			// will send blank object , just like the blank page we see after registration
			
			// give message to user
			session.setAttribute("message", new Message("Successfully Registered !!", "alert-success"));
			return "signup";
		}
		catch(Exception e)
		{
			e.printStackTrace();
			// to show message to user on page
			model.addAttribute("user", user); // show the details of user only like what they have entered
			// give message to user
			session.setAttribute("message", new Message("something went wrong !!"+e.getMessage(), "alert-danger"));
			// again show the 'signup' page with all the details he has entered
			return "signup";
		}
	}
	
	    // handler for custom login
		@GetMapping("/signin")
		public String customLogin(Model model)
		{	
			model.addAttribute("title", "Login Page");
			return "login";
		}
}
