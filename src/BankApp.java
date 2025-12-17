import org.w3c.dom.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.stream.*;
import javax.xml.validation.*;
import java.io.File;
import java.math.BigDecimal;
import java.util.*;
import java.util.logging.*;

public class BankApp {
  
    private static final Logger LOGGER = Logger.getLogger(BankApp.class.getName());

    public static void main(String[] args) {
        setupLogger();
        
       
        String xmlFile = "BankDeposits.xml";
        String xsdFile = "BankDeposits.xsd";
        String xslFile = "grouping.xsl";
        String resultXmlFile = "BankDeposits_New.xml";

        try {
            LOGGER.info("Початок роботи програми.");

           
            if (validateXMLSchema(xsdFile, xmlFile)) {
                LOGGER.info("Валідація пройшла успішно.");
                
              
                List<Deposit> deposits = parseWithDOM(xmlFile);
                LOGGER.info("Зчитано " + deposits.size() + " депозитів.");

               
                LOGGER.info("Сортування депозитів за сумою...");
                Collections.sort(deposits, Deposit.byAmountComparator);
                
                
                for (Deposit d : deposits) {
                    System.out.println(d);
                }

             
                LOGGER.info("Виконання XSLT трансформації...");
                transformXML(xmlFile, xslFile, resultXmlFile);
                LOGGER.info("Трансформацію завершено. Перевірте файл " + resultXmlFile);
                
            } else {
                LOGGER.severe("XML не відповідає схемі XSD.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Сталася помилка: ", e);
        }
    }

   
    private static void setupLogger() {
        LogManager.getLogManager().reset();
        Logger rootLogger = Logger.getLogger("");
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.INFO);
       
        handler.setFormatter(new SimpleFormatter() {
            @Override
            public synchronized String format(LogRecord lr) {
                return String.format("[%s] %s%n", lr.getLevel(), lr.getMessage());
            }
        });
        rootLogger.addHandler(handler);
    }

  
public static boolean validateXMLSchema(String xsdPath, String xmlPath) {
    try {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = factory.newSchema(new File(xsdPath));
        Validator validator = schema.newValidator();
        
       
        validator.setErrorHandler(new org.xml.sax.ErrorHandler() {
            @Override
            public void warning(org.xml.sax.SAXParseException e) {
                LOGGER.warning("Line " + e.getLineNumber() + ": " + e.getMessage());
            }
            @Override
            public void error(org.xml.sax.SAXParseException e) {
                LOGGER.severe("ПОМИЛКА (Рядок " + e.getLineNumber() + "): " + e.getMessage());
            }
            @Override
            public void fatalError(org.xml.sax.SAXParseException e) {
                LOGGER.severe("КРИТИЧНА ПОМИЛКА (Рядок " + e.getLineNumber() + "): " + e.getMessage());
            }
        });

        validator.validate(new StreamSource(new File(xmlPath)));
        return true;
    } catch (Exception e) {
        LOGGER.severe("Валідація перервана: " + e.getMessage());
        return false;
    }
}

    
    public static List<Deposit> parseWithDOM(String xmlPath) throws Exception {
        List<Deposit> list = new ArrayList<>();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new File(xmlPath));

        
        doc.getDocumentElement().normalize();

        NodeList nodeList = doc.getElementsByTagName("Deposit");

        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) node;
                Deposit d = new Deposit();
                
               
                d.setAccountId(elem.getAttribute("accountId"));
                d.setType(elem.getAttribute("type"));
                
              
                d.setName(getTagValue("Name", elem));
                d.setCountry(getTagValue("Country", elem));
                d.setDepositor(getTagValue("Depositor", elem));
                d.setAmount(new BigDecimal(getTagValue("Amount", elem)));
                d.setProfitability(new BigDecimal(getTagValue("Profitability", elem)));
                d.setTimeConstraints(Integer.parseInt(getTagValue("TimeConstraints", elem)));
                
                list.add(d);
            }
        }
        return list;
    }

   
    private static String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag).item(0).getChildNodes();
        Node node = (Node) nodeList.item(0);
        return node.getNodeValue();
    }

   
    public static void transformXML(String xmlPath, String xslPath, String resultPath) throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        Source xslt = new StreamSource(new File(xslPath));
        Transformer transformer = factory.newTransformer(xslt);
        Source text = new StreamSource(new File(xmlPath));
        transformer.transform(text, new StreamResult(new File(resultPath)));
    }
}