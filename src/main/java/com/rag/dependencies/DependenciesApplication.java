package com.rag.dependencies;

import java.io.File;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.rag.dependencies.Services.QueryService;
import com.rag.dependencies.Services.XmlDocumentIngestor;

@SpringBootApplication
public class DependenciesApplication implements CommandLineRunner {

	@Autowired
	private XmlDocumentIngestor ingestor;

	@Autowired
	private QueryService queryService;

	// @Autowired
	// private XmlQueryService queryService;

	public static void main(String[] args) {
		SpringApplication.run(DependenciesApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {

		if (args.length < 1) {
            System.out.println("Please provide the folder path as the first argument.");
            return;
        }

		String folderPath = args[0];
        File[] xmlFiles = ingestor.ingestFolder(folderPath);

		 if (xmlFiles == null || xmlFiles.length == 0) {
            System.out.println("No XML files found in the folder: " + folderPath);
            return;
        }

		for (File xmlFile : xmlFiles) {
			ingestor.ingestXmlFile(xmlFile);
		}


		Scanner scanner = new Scanner(System.in);
        System.out.println("Enter your question (type 'exit' to quit):");

        while (true) {
            System.out.print("> ");
            String question = scanner.nextLine();
            if ("exit".equalsIgnoreCase(question.trim())) {
                break;
            }
            String answer = queryService.ask(question);
            System.out.println("Answer: " + answer);
        }

        scanner.close();

		//String question = "Are there any spring ai dependencies and in which files";
		//String answer = queryService.ask(question);

		//System.out.println("Answer: " + answer);

		//question = "Are there any spring test dependencies and in which files. Please give me the dependency name";
	//	answer = queryService.ask(question);

	//	System.out.println("Answer: " + answer);

	}

}
