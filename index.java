import java.io.*;
import java.util.*;

class FH {
    String fileCreationDate;

    FH() {
        this.fileCreationDate = "22052025";
    }

    public String toLine(int index) {
        return String.format("%09d^FH^SL1^R^%s^000000001^D^RCHS00863C^000000001^ORACLE^^^^^^^^^", index, fileCreationDate);
    }
}

class BH {
    String totalTaxDeposited;
    String maxChallanNo;

    BH() {
        this.totalTaxDeposited = "00000051000.00";
        this.maxChallanNo = "00001";
    }

    public String toLine(int index) {
        return String.format(
                "%09d^BH^000000001^%s^24Q^^^^^^^^RCHS00863C^^AAACS7062F^202526^202425^Q4^STEEL AUTHORITY OF INDIA LTD,
				BOKAROPLANT^BOKARO STEEL PLANT^PAY ACCOUNTS SECTION^ADMINSTRATIVE BUILDING^SAIL BOKARO STEEL PLANT^
				BOKARO STEEL CITY^35^827001^payacbsl@gmail.com^06542^240227^N^K^VINOD KUMAR^G.M.(F&A)^PAY ACCOUNTS SECTION^
				ADMINSTRATIVE BUILDING^SAIL BOKARO STEEL PLANT^BOKARO STEEL CITY^JHARKHAND^35^827001^vinod.kumar@sail.in
				8986872820^06542^240795^N^%s^^000000000^^N^N^^^^^^^^^ADWPK4798E^^^06542^240300^PAYACBSL@GMAIL.COM^06542^
				240130^VINOD.KUMAR@SAIL.IN^^^^",index, maxChallanNo, totalTaxDeposited);
    }
}

public class index {

    static class Record {
        String stno, incomePay, incomeRent, incomeTotal, mmy, ind, etds, tax, cess, name, pan, chalan, qtr, surcharge;

        Record(String[] data) {
            this.stno = data[0];
            this.incomePay = data[1];
            this.incomeRent = data[2];
            this.incomeTotal = data[3];
            this.mmy = data[4];
            this.ind = data[5];
            this.etds = data[6];
            this.tax = data[7];
            this.cess = data[8];
            this.name = data[9];
            this.pan = data[10];
            this.chalan = data[11];
            this.qtr = data[12];
            this.surcharge =  data[13] ;
        }
    }
private static int ParseInt(String val) {
        try {
            return Integer.parseInt(val.trim());
        } catch (Exception e) {
            return 0;
        }
    }
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader("TAX_INCOME_ETDS_.csv"));
        BufferedWriter writer = new BufferedWriter(new FileWriter("Q4_details.txt"));


    Map<String, List<Record>> chalanGroups = new HashMap<>();

    String line;

    while ((line = br.readLine()) != null) {

    String[] cols = line.split(",", -1);  

    Record record = new Record(cols);

    if (record.qtr.equals("Q4")) {
        if (!chalanGroups.containsKey(record.chalan)) {
            chalanGroups.put(record.chalan, new ArrayList<>());
        }
        chalanGroups.get(record.chalan).add(record);
    }
}
br.close();

int recordCounter = 1;

FH fh = new FH();
writer.write(fh.toLine(recordCounter++));
writer.newLine();

BH bh = new BH();
writer.write(bh.toLine(recordCounter++));
writer.newLine();

   for (String chalanNo : chalanGroups.keySet()) {

    List<Record> records = chalanGroups.get(chalanNo);

    int totalTDS = 0, totalCess = 0, totalETDS = 0;
    for (Record r : records) {
        totalTDS += ParseInt(r.tax);
        totalCess += ParseInt(r.cess);
        totalETDS += ParseInt(r.etds);
    }

    int ddCount = records.size();  

   
    String bsrCode = "1234567";
    String chalanDate = "22052025";
    String prdFrom = "01012024";
  

    String cdLine = String.format("%09d^CD^%09d^%09d^%09d^N^^^^^^^^^%05d^^^^^^%s^^%s^^^^%012d.00^%012d.00^%012d.00^
	%012d.00^%012d.00^%012d.00^^%012d.00^%012d.00^%012d.00^%012d.00^%012d.00^%012d.00^%012d.00^^N^^%012d.00^200^",
	recordCounter++, 1, Integer.parseInt(chalanNo), ddCount, Integer.parseInt(chalanNo),bsrCode, chalanDate,totalTDS,
	0, totalCess, 0, 0, totalETDS,totalETDS, totalTDS, 0, totalCess, totalETDS,0, 0, 0);
    writer.write(cdLine);
    writer.newLine();

    int ddSerial = 1;
    for (Record r : records) {
        int tds = ParseInt(r.tax);
        int cess = ParseInt(r.cess);
        int etds = ParseInt(r.etds);
        int paid = ParseInt(r.incomePay);
        int surcharge = ParseInt(r.surcharge);
        int stno = ParseInt(r.stno);

        String ddLine = String.format("%09d^DD^%09d^%09d^%09d^O^%09d^^^%-10s^^^%-75s^%012d.00^%012d.00^
		%012d.00^%012d.00^^%012d.00^^^%012d.00^ %s^%s^%s^^^^^^^^92A^^^^^^^^^^^^^^^^^^^^^^^^^",recordCounter++, 1, 
		Integer.parseInt(chalanNo), ddSerial++,stno, r.pan, r.name,tds, surcharge, cess, etds,etds, paid,prdFrom,
		prdFrom, chalanDate );

        writer.write(ddLine);
        writer.newLine();
    }
}

writer.close();
        System.out.println(" Q4_details.txt created");
    }

}