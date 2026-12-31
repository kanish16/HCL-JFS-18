import java.util.List;
import java.util.function.Predicate;
import java.util.DoubleSummaryStatistics;
import java.util.Optional;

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
		
		long passedCount = students.stream()
			.filter(student -> student.marks() >= 50)
			.count();
		
		DoubleSummaryStatistics statistics = students.stream()
			.mapToDouble(Student::marks)
			.summaryStatistics();
		
		int searchId = 101;
		
		Optional<Student> searchedStudent = students.stream()
			.filter(student -> student.StudentId() == searchId)
			.findFirst();
		
		String searchResult = searchedStudent
			.map(student -> "Student Found: " + student.name()
				+ "| Marks: " + student.marks())
			.orElse("Student not found with ID: " + searchId);
		
		double highestMark = statistics.getMax();
		double averageMark = statistics.getAverage();
		
		System.out.println("\nStudent Search Result");
		System.out.println("--------------------------------");
		System.out.println(searchResult);
		
		
	}
}
