package lea;

import java.io.*;
import java.nio.charset.StandardCharsets;

//import java_cup.Lexer;
//import java_cup.Lexer;
import lea.Node.*;
import lea.Reporter.Phase;

public class Main {

	public static final String defaultProgram = """
			enregistrement Point
			début
				x : entier;
				y : entier;
			fin
			enregistrement Cercle
			début
				centre : Point;
				rayon : entier;
			fin
			algorithme
			variables
				p : Point;
				c : Cercle;
				d : Point;
			début
				p <- Point(6, 8);
				c <- Cercle(Point(3, 4), 5);
				d <- Point(c.centre.x - p.x, c.centre.y - p.y);
				si d.x * d.x + d.y * d.y = c.rayon * c.rayon alors
					écrire(p, " est sur le cercle ", c);
				fin si
			fin
			""";

	public static void main(String[] args) throws Exception {
		if(args.length >= 1) {
			executeFromFile(args[0]);
		} else {
			executeFromString(defaultProgram);
		}
	}

	public static void executeFromFile(String fileName) {
		try(Reader reader = new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8)) {
			execute(reader);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void executeFromString(String program) {
		try(Reader reader = new StringReader(program)) {
			execute(reader);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static void execute(Reader reader) {

		Reporter reporter = new Reporter();
		boolean hasErrors = false;

		// Analyse lexicale
		Lexer lexer = new Lexer(reader, reporter);

		// Analyse syntaxique
		Parser parser = new Parser(lexer,reporter);
		Program program = parser.parseProgram();
		hasErrors |= reporter.reportErrors(Phase.LEXER);
		hasErrors |= reporter.reportErrors(Phase.PARSER);

		// Analyse statique
		var Analyser = new Analyser(reporter);
		Analyser.analyse(program);
		hasErrors |= reporter.reportErrors(Phase.STATIC);

		// Analyse de types
		var typeChecker = new TypeChecker(reporter);
		typeChecker.checkProgram(program);
		hasErrors |= reporter.reportErrors(Phase.TYPE);

		// Exécution
		if(hasErrors) return;
		Interpreter interpreter = new Interpreter(reporter, program);
		interpreter.execute(program);
		reporter.reportErrors(Phase.RUNTIME);
	}

}
