import java.util.List;
import java.util.function.Predicate;

public class  StudentManagement{
	
	record Student(int StudentId, String name, double marks) {}

	public static void main(String[] args) {
		List<Student> students = List.of(
			new Student(101, "Arun", 85),
            new Student(102, "Bala", 45),
            new Student(103, "Charan", 67),
            new Student(104, "Divya", 38),
            new Student(105, "Eswar", 92),
            new Student(106, "Farah", 50),
            new Student(107, "Gokul", 72),
            new Student(108, "Hari", 30),
            new Student(109, "Isha", 88),
            new Student(110, "John", 55)
			);
		
		Predicate<Student> passedStudent = student -> student.marks() >= 50;
		
		students.stream().filter(passedStudent).forEach(System.out::println);
		
	}
}
