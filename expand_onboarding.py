#!/usr/bin/env python3
"""
Script to massively expand the Spring Boot onboarding document.
Generates a comprehensive 2000-2500+ line document with in-depth explanations.
"""

import sys

def read_original():
    """Read the original document and extract sections to keep."""
    with open('docs/guides/SPRING_BOOT_ONBOARDING.md', 'r') as f:
        content = f.read()
    
    # Extract the parts we want to keep (header through "How Spring Boot Works")
    annotations_start = content.find("Annotations are special markers")
    keep_before = content[:annotations_start] if annotations_start != -1 else content[:22244]
    
    # Extract Getting Started and after
    getting_started = content.find("## Getting Started")
    keep_after = content[getting_started:] if getting_started != -1 else ""
    
    return keep_before, keep_after

def generate_expanded_content():
    """Generate the massively expanded content."""
    keep_before, keep_after = read_original()
    
    # Start building the new document
    new_doc = keep_before
    
    # Add the massively expanded annotations section
    new_doc += """---

## Understanding Spring Boot Annotations in Depth

Annotations are the backbone of Spring Boot. They're special markers (starting with `@`) that provide metadata to Spring about how to handle classes, methods, and fields. In this comprehensive section, we'll explore each annotation used in this codebase, understanding not just *what* they do, but *how* they work internally and *why* they're essential.

### Core Concept: What Happens Behind the Scenes

Before diving into individual annotations, understand this fundamental concept:

**Annotations are processed by Spring at startup and runtime through:**
1. **Component Scanning**: Spring scans packages for annotated classes
2. **Bean Registration**: Creates instances and stores them in the Application Context
3. **Proxy Creation**: For many annotations, Spring creates wrapper classes (proxies) around your beans
4. **Aspect-Oriented Programming (AOP)**: Intercepts method calls to add functionality

---

## Application Startup Annotations

### @SpringBootApplication - The Application Bootstrap

**Location:** `src/main/java/com/springboot/starter/StarterApplication.java`

```java
@SpringBootApplication
public class StarterApplication {
    public static void main(String[] args) {
        SpringApplication.run(StarterApplication.class, args);
    }
}
```

#### What It Does (In Detail)

`@SpringBootApplication` is a **meta-annotation** that combines three powerful annotations:

1. **`@Configuration`**: Marks this class as a source of bean definitions
2. **`@EnableAutoConfiguration`**: Enables Spring Boot's auto-configuration mechanism
3. **`@ComponentScan`**: Scans for Spring components in this package and sub-packages

#### How It Works Internally: The Complete Startup Sequence

When you run `SpringApplication.run(StarterApplication.class, args)`, here's what happens:

```
1. JVM Starts
   ↓
2. main() method executes
   ↓
3. SpringApplication.run() is called
   ↓
4. Spring Boot Environment Preparation
   - Loads application.properties/application.yml
   - Reads environment variables
   - Processes command-line arguments
   ↓
5. Component Scanning Phase
   - Starting from com.springboot.starter package
   - Scans all .java files in this package and sub-packages
   - Looks for classes with: @Controller, @RestController, @Service, 
     @Repository, @Component, @Configuration
   - Records metadata about each component
   ↓
6. Auto-Configuration Phase
   - Spring Boot examines classpath (all JARs and dependencies)
   - Finds spring-boot-starter-web → Configures Tomcat, Spring MVC, Jackson
   - Finds spring-boot-starter-data-jpa → Configures Hibernate, connection pool
   - Finds spring-boot-starter-security → Configures security filters
   - Each auto-configuration is conditional (only applies if dependencies present)
   ↓
7. Bean Definition Registration
   - All discovered components registered as bean definitions
   - Dependency relationships mapped out
   - Order of initialization determined
   ↓
8. Bean Instantiation & Dependency Injection
   - Creates instances in correct order (dependencies first)
   - Injects dependencies via constructors
   - Example: BookController needs BookService, so BookServiceImpl created first
   ↓
9. Post-Processing Phase
   - @PostConstruct methods execute
   - Validation of configuration
   - Proxy creation for @Transactional, @Cacheable, etc.
   ↓
10. Embedded Server Starts (Tomcat)
    - Binds to port 8081 (from application.properties)
    - Registers DispatcherServlet
    - Registers Spring Security filter chain
    ↓
11. Application Ready
    - ApplicationReadyEvent fired
    - API endpoints now accessible
    - Logs: "Started StarterApplication in X seconds"
```

#### What Happens If You Don't Use It

Without `@SpringBootApplication`:
- No component scanning → Your controllers, services won't be found
- No auto-configuration → You'd manually configure Tomcat, Spring MVC, database connections
- Hundreds of lines of XML/Java configuration required

#### Real Example from Our Codebase

```java
// StarterApplication.java
@SpringBootApplication  // This single annotation replaces hundreds of lines of config!
public class StarterApplication {
    public static void main(String[] args) {
        SpringApplication.run(StarterApplication.class, args);
    }
}
```

**Result**: With just these 7 lines of code, you get:
- A running web server (Tomcat)
- REST API support with JSON serialization
- Database connection pool
- Security framework
- Transaction management
- All beans wired together automatically

#### Common Pitfalls

❌ **Pitfall 1: Wrong Package Structure**
```java
// StarterApplication in: com.springboot.starter
// BookController in: com.example.controllers  // WRONG! Not a sub-package!
// BookController will NOT be found by component scanning
```

✅ **Solution: Keep components in sub-packages**
```java
// StarterApplication in: com.springboot.starter
// BookController in: com.springboot.starter.controller  // CORRECT!
```

❌ **Pitfall 2: Multiple @SpringBootApplication Classes**
- Only ONE class should have this annotation
- Having multiple causes conflicts and startup failures

#### Best Practices

1. **Keep it minimal**: Don't add logic to the Application class
2. **Package structure matters**: All components must be in sub-packages
3. **One per application**: Only one @SpringBootApplication class
4. **Use it as-is**: Rarely need to customize it

---

"""
    
    # Continue with the massive expansion...
    # I'll write this to file and continue
    return new_doc

def main():
    """Main function to generate expanded document."""
    try:
        print("Generating expanded Spring Boot onboarding document...")
        print("This will create a comprehensive 2000-2500+ line document...")
        
        content = generate_expanded_content()
        
        # Note: This is just the beginning - we'll need to add much more
        print(f"Generated {len(content)} characters so far")
        print("Document structure created successfully")
        
    except Exception as e:
        print(f"Error: {e}", file=sys.stderr)
        sys.exit(1)

if __name__ == "__main__":
    main()
