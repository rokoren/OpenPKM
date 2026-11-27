/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface Document extends TitleProviderExt, LanguageProviderExt
{
    String PROP_TITLE             = "document.title"; 
    String PROP_PUBLISH_DATE      = "document.publish.date";  
    String PROP_LANGUAGE          = "document.language";  
    String PROP_ORGANIZATION      = "document.organization"; 
    String PROP_DOCUMENT_NUMBER   = "document.number"; 
    String PROP_DOCUMENT_TYPE     = "document.type"; 
    
    String getOrganization();
    void setOrganization(String organization);
    LocalDate getPublishDate();
    void setPublishDate(LocalDate date);    
    String getDocumentNUmber(String number);
    void setDocumentNumber(String number);    
    Type getDocumentType();
    void setDocumentType(Type type);    
    
    public enum Category
    {
        ADMINISTRATIVE_AND_BUSINESS("Administrative and Business", IconsProvider.ICON.BUSINESS),
        LEGAL("Legal Documents", IconsProvider.ICON.BALANCE),
        FINANCIAL_AND_ACCOUNTING("Financial and Accounting", IconsProvider.ICON.BANK),
        TEHNICAL_AND_PROFESSIONAL("Technical and Professional", IconsProvider.ICON.TOOLS),
        MEDICAL_AND_HEALTHCARE("Medical and Healthcare", IconsProvider.ICON.HEART),
        PERSONAL("Personal", IconsProvider.ICON.USER);                
        
        private final String name;
        private final IconsProvider.ICON icon;

        Category(String name, IconsProvider.ICON icon) 
        {
            this.name = name;
            this.icon = icon;
        }        

        @Override
        public String toString() 
        {
            return name;
        }
        
        public IconsProvider.ICON getIcon()
        {
            return icon;
        }        
        
        public static Optional<Type> get(String name) {
            return Arrays.stream(Type.values())
                    .filter(type -> type.name.equalsIgnoreCase(name))
                    .findFirst();
        }         
    }
    
    public enum Type 
    {
        BUSSINESS_LETTER(Category.ADMINISTRATIVE_AND_BUSINESS, "Business Letter"),
        MEETING_MINUTES(Category.ADMINISTRATIVE_AND_BUSINESS, "Meeting Minutes"),
        WORK_REPORT(Category.ADMINISTRATIVE_AND_BUSINESS, "Work Report"),
        CONTRACT(Category.LEGAL, "Contract"),
        RESOLUTION(Category.LEGAL, "Resolution"),
        POWER_OF_ATTORNEY(Category.LEGAL, "Power of Attorney"),
        INVOICE(Category.FINANCIAL_AND_ACCOUNTING, "Invoice"),
        PRO_FORMA_INVOICE(Category.FINANCIAL_AND_ACCOUNTING, "Pro Forma Invoice"),
        PAYSLIP(Category.FINANCIAL_AND_ACCOUNTING, "Payslip"),
        TAX_RETURN(Category.FINANCIAL_AND_ACCOUNTING, "Tax Return"),
        WARRANTY_CERTIFICATE(Category.TEHNICAL_AND_PROFESSIONAL, "Warranty Certificate"),        
        TECHNICAL_REPORT(Category.TEHNICAL_AND_PROFESSIONAL, "Technical Report"),
        CERTIFICATE(Category.TEHNICAL_AND_PROFESSIONAL, "Certificate"),        
        IDENTITY_CARD(Category.PERSONAL, "Identity Card"),
        PASSPORT(Category.PERSONAL, "Passport"),
        DIPLOMA(Category.PERSONAL, "Diploma"),
        CV(Category.PERSONAL, "CV"),
        MEDICAL_REPORT(Category.MEDICAL_AND_HEALTHCARE, "Medical Report"),
        LAB_RESULTS(Category.MEDICAL_AND_HEALTHCARE, "Lab Results"),
        PRESCRIPTION(Category.MEDICAL_AND_HEALTHCARE, "Prescription"),
        MEDICAL_CERTIFICATE(Category.MEDICAL_AND_HEALTHCARE, "Medical Certificate"),        
        DISCHARGE_SUMMARY(Category.MEDICAL_AND_HEALTHCARE, "Discharge Summary");        
        
        private final Category category;        
        private final String name;

        Type(Category category, String name) 
        {
            this.category = category;
            this.name = name;
        }
        
        public Category getCategory()
        {
            return category;
        }

        @Override
        public String toString() 
        {
            return name;
        }
        
        public static Optional<Type> get(String name) {
            return Arrays.stream(Type.values())
                    .filter(type -> type.name.equalsIgnoreCase(name))
                    .findFirst();
        }     
    }       
}
