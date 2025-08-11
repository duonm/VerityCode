package generator;

import example.UserDTO;

/**
 * Code Generator Example
 */
public class GeneratorExample {
    
    public static void main(String[] args) {
        System.out.println("=== High Performance Code Generator ===\n");
        
        // Define a temporary source model class for analysis
        class TempUserModel {
            private Integer id;
            private String name;
            private int age;
            private java.util.List<String> hobbies;
            private String email;
        }
        
        Class<?> sourceClass = TempUserModel.class;
        System.out.println("Source Model: " + sourceClass.getSimpleName());
        System.out.println("Target Model: " + UserDTO.class.getSimpleName());
        System.out.println();
        
        // Generate converter code
        String code = CodeGenerator.generateConverter(sourceClass, UserDTO.class);
        
        // Save to file
        String filePath = "src/main/java/example/UserModel.java";
        CodeGenerator.saveToFile(code, filePath);
        
        System.out.println("✅ Converter code generated");
        System.out.println("✅ Same fields auto-mapped");
        System.out.println("✅ Special fields marked as TODO");
        System.out.println();
        System.out.println("📝 Next steps:");
        System.out.println("1. Open generated UserModel.java file");
        System.out.println("2. Implement TODO marked special field conversion logic");
        System.out.println();
        System.out.println("🚀 Framework advantages:");
        System.out.println("- Zero reflection calls, highest performance");
        System.out.println("- Same fields auto-mapped, only handle special ones");
        System.out.println("- Clear and debuggable code");
        System.out.println("- Support for bulk conversion");
    }
    
    /**
     * Temporary source model for demonstration
     */
    public static class TempUserModel {
        private Integer id;
        private String name;
        private int age;
        private java.util.List<String> hobbies;
        private String email;
        
        // Constructor
        public TempUserModel() {}
        
        public TempUserModel(Integer id, String name, int age, java.util.List<String> hobbies, String email) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.hobbies = hobbies;
            this.email = email;
        }
        
        // Getters and Setters
        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        
        public java.util.List<String> getHobbies() { return hobbies; }
        public void setHobbies(java.util.List<String> hobbies) { this.hobbies = hobbies; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}