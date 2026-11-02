package com.saumrit.myfirstaiapp.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RandomDataLoader {

    public final VectorStore vectorStore;


    public RandomDataLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    //@PostConstruct  //this is commented as i am loading documents using the restClient for Qdrant VectorDatastore.
    public void  loadSentenceIntoVectorStore(){
        List<String> sentences = List.of(
                "The standard workweek consists of 40 hours scheduled from Monday through Friday.",
                "Standard office hours are 9:00 AM to 6:00 PM including a 1-hour lunch break.",
                "Employees may adjust their start time between 8:00 AM and 10:00 AM provided they complete 8 daily working hours.",
                "All employees must log their daily attendance via the company HR portal or biometric system upon arrival and departure.",
                "Consistent lateness of more than 3 times a month without prior manager approval may result in a formal review.",

                // Leave Policy
                "Employees are accrued 18 days of Privilege Leave and allotted 12 days of Casual & Sick Leave per calendar year.",
                "The company observes 10 mandatory public holidays per year based on a calendar published every December.",
                "Female employees are entitled to 26 weeks of paid Maternity Leave, and male employees receive 2 weeks of paid Paternity Leave.",
                "Up to 5 consecutive days of paid Bereavement Leave is provided for the death of an immediate family member.",
                "Planned leaves must be submitted 5 business days in advance, while unplanned leaves must be reported by 9:30 AM on the day of absence.",
                "A maximum of 10 unused Privilege Leaves can be carried over to the next calendar year while excess leaves will lapse.",

                // Compensation & Benefits
                "Salaries are processed and credited to employee bank accounts on the last working day of each month.",
                "Non-exempt employees working beyond 40 hours a week with manager approval are eligible for overtime compensation or compensatory off.",
                "Discretionary performance bonuses are evaluated annually based on individual KPIs and overall company profitability.",
                "Official business expenses must be submitted with valid receipts by the 25th of the month for payroll reimbursement.",

                // Dress Code Policy
                "From Monday to Thursday employees must wear business casual attire including collared shirts, blouses, trousers, and formal footwear.",
                "Fridays follow a smart casual dress code allowing clean, dark-wash jeans, polo shirts, and clean sneakers.",
                "Prohibited attire at all times includes sweatpants, gym wear, flip-flops, and clothing with offensive graphics."
        );

        List<Document> documents= sentences.stream().map(Document::new).toList();
        vectorStore.add(documents);
    }

    public void loadDocumentsV2(Resource resource){
        TikaDocumentReader tikaDocumentReader= new TikaDocumentReader(resource);
        List<Document> documents= tikaDocumentReader.get();

        TextSplitter textSplitter=
        TokenTextSplitter.builder().withChunkSize(50).withMaxNumChunks(300).build();

        vectorStore.add(textSplitter.split(documents));

    }
}
