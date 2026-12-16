package com.autosalvage.controller;
import com.autosalvage.dto.RegisterRequest;import com.autosalvage.entity.User;import com.autosalvage.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;import jakarta.servlet.http.HttpSession;import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;import org.springframework.security.core.context.SecurityContext;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.security.web.context.HttpSessionSecurityContextRepository;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import java.util.Map;
@RestController @RequestMapping("/api/auth") public class AuthController{
 private final UserRepository users;private final PasswordEncoder passwords;
 public AuthController(UserRepository users,PasswordEncoder passwords){this.users=users;this.passwords=passwords;}
 @PostMapping("/register") public Map<String,Object> register(@Valid @RequestBody RegisterRequest body,HttpServletRequest request){if(users.findByEmail(body.email()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");User user=users.save(new User(body.name(),body.email().toLowerCase(),passwords.encode(body.password())));signIn(user,request);return profile(user);}
 @PostMapping("/login") public Map<String,Object> login(@RequestBody Map<String,String> body,HttpServletRequest request){User user=users.findByEmail(body.getOrDefault("email","").toLowerCase()).filter(u->passwords.matches(body.getOrDefault("password",""),u.getPassword())).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect"));signIn(user,request);return profile(user);}
 @PostMapping("/logout") public void logout(HttpServletRequest request){request.getSession().invalidate();SecurityContextHolder.clearContext();}
 @GetMapping("/me") public Map<String,Object> me(){return users.findById(currentId()).map(this::profile).orElseThrow();}
 private void signIn(User user,HttpServletRequest request){var auth=new UsernamePasswordAuthenticationToken(user.getId().toString(),null,java.util.List.of());SecurityContext context=SecurityContextHolder.createEmptyContext();context.setAuthentication(auth);SecurityContextHolder.setContext(context);request.getSession(true).setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,context);}
 public static Long currentId(){try{return Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getName());}catch(Exception e){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);}}
 private Map<String,Object> profile(User u){return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail());}
}
