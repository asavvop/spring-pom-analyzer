package com.rag.dependencies.Services;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.xml.parsers.*;
import org.w3c.dom.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Component
public class XmlDocumentIngestor {

    @Autowired
    private VectorStore vectorStore;

    public File[] ingestFolder(String folderPath) {

        // List all XML files in a folder
        File folder = new File(folderPath);
        File[] xmlFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));

        return xmlFiles;

    }

    public void ingestXmlFile(File xmlFile) throws Exception {

        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        org.w3c.dom.Document doc = dBuilder.parse(xmlFile);
        doc.getDocumentElement().normalize();

        NodeList dependencies = doc.getElementsByTagName("dependency");
        List<Document> docs = new ArrayList<>();

        for (int i = 0; i < dependencies.getLength(); i++) {
            Element dep = (Element) dependencies.item(i);
            String textChunk = String.format(
                    "Group : %s, Dependency: %s, File: %s.",
                    dep.getElementsByTagName("groupId").item(0) != null ? String.join(" ",
                            dep.getElementsByTagName("groupId").item(0).getTextContent().split("\\.")) : "N/A",
                    dep.getElementsByTagName("artifactId").item(0) != null
                            ? String.join(" ",
                                    dep.getElementsByTagName("artifactId").item(0).getTextContent().split("\\."))
                            : "N/A",
                   xmlFile.getAbsolutePath());
            docs.add(new Document(textChunk));
        }

        // Store document embeddings in the vector store
        vectorStore.add(docs);
    }
}
