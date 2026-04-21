import java.util.*;
import java.net.*;
import java.math.*;
import java.io.*;
/////////////////////////////////////////////////////////////////////
//
// A server that provides answers to some questions sent
// from a client (in abbreviated form). The question/answer
// pairs are stored in the file qa.txt, one per line.
// Each question and answer are separated by a semicolon.
// The questions and answers are loaded into a map.
//
// Note that the desired port number is supplied as the
// first argument on the command-line.
//
// USAGE: java qaserver <PORT>
//
// where <PORT> is the desired port #.
//
// Intial Author: M. Halper
// Modified by: Jack Johnson
// Date: 4/19/2026
// Project 2 Part A QA Server 2 modification to add functions add, sub, mult, and shuffle
// Some notes: Had to implement proper tabbing to the source file qaserver.java because when i copy paste it into vscode there is no tabs or spacing, 
// I ocnverted it into a sequential server because the server facilities complex math logic(big decimal operations, namely add, sub, mult, and shuffle)
// additionally it persistently runs i removed the closing of the server socket so that the only way the server can be clsoed
// is by using control + c to kill the server
/////////////////////////////////////////////////////////////////////
public class qaserver2
{
    public static final String USAGE = "USAGE: java qaserver <PORT>";
    public static final int SCALE = 8;
    public static void main(String[] args)
    {
        // Use a map to hold the question/answer pairs
       // Map<String, String> qa_map;
        ServerSocket serverSocket;
        Socket socket;
        String inputLine;
        String outputLine;
        //String answer;
        int port;
        //String qa_line;
       // String[] qa_pair;
        try
        {
            // use the port indicated on command-line
            port = Integer.parseInt(args[0]);
            // create a server socket
            serverSocket = new ServerSocket(port);
            // Listen for a connection request from a client
            while(true)
            {
                socket = serverSocket.accept();
                // Establish the input and output streams on the socket
                PrintWriter out = new
                        PrintWriter(socket.getOutputStream(), true);
                Scanner in = new Scanner(new
                        InputStreamReader(socket.getInputStream()));
                // load the q/a map from the file
                //File infile = new File(QA_FILE);
                //Scanner fsc = new Scanner(infile);
                /*qa_map = new HashMap<String, String>();
                while(fsc.hasNext())
                {
                    qa_line = fsc.nextLine();
                    // extract the current q/a pair
                    qa_pair = qa_line.split(";");
                    // put this q/a pair in the map;
                    // trim leading and trailing whitespace.
                    // Also, normalize the key to all lowercase
                    qa_map.put(qa_pair[0].trim().toLowerCase(), qa_pair[1].trim());   //syntax to put the q/a pair in the map qamap.put()
                }*/
                // Keep answering questions until the client wants to quit
                
                BigDecimal input1;
                BigDecimal input2;
                BigDecimal result;

                    // get a string from the client
                    inputLine = in.nextLine();
                    // convert it to lowercase (note: keys are lowercase)
                    inputLine = inputLine.toLowerCase();
                    // If it's "quit," we're done
                    String bigDecimalUnchecked1 = in.nextLine(); //first number
                    String bigDecimalUnchecked2 = in.nextLine(); //second number
                //this checks the errors in order so that none are skipped
                if(!inputLine.equals("add") && !inputLine.equals("sub")&& !inputLine.equals("mult") && !inputLine.equals("shuffle"))
                {
                    outputLine = "Unknown operation";
                }
                else if(!isBigDecimalNumber(bigDecimalUnchecked1) && !isBigDecimalNumber(bigDecimalUnchecked2))
                {
                    outputLine = "Both values: not numbers";
                }
                else if(!isBigDecimalNumber(bigDecimalUnchecked1))
                {
                    outputLine = "First value: not a number";
                }
                else if(!isBigDecimalNumber(bigDecimalUnchecked2))
                {
                    outputLine = "Second value: not a number";
                }
                else
                {
                    input1 = new BigDecimal(bigDecimalUnchecked1);
                    input2 = new BigDecimal(bigDecimalUnchecked2);
                    if(inputLine.equals("add"))
                    {
                        result = input1.add(input2).setScale(SCALE, RoundingMode.HALF_UP);
                        outputLine = result.toPlainString();
                    }
                    else if(inputLine.equals("sub"))
                    {
                        result = input1.subtract(input2).setScale(SCALE, RoundingMode.HALF_UP);
                        outputLine = result.toPlainString();
                    }
                    else if(inputLine.equals("mult"))
                    {
                        result = input1.multiply(input2).setScale(SCALE, RoundingMode.HALF_UP);
                        outputLine = result.toPlainString();
                    }
                    else
                    {
                        outputLine = shuffle(bigDecimalUnchecked1, bigDecimalUnchecked2);
                    }
                
                        
                        /* 
                        // Produce the appropriate response to the
                        // client's question. Try to get the answer
                        // from the qa_map. If it's not there
                        // (i.e., answer comes back null), then
                        // it is an unknown question
                        answer = qa_map.get(inputLine1);
                        outputLine = (answer != null)? answer : "Error: unknown question";
                        // send the response to the client
                        out.println(outputLine);
                        */
                }
                out.println(outputLine);
                out.close();
                in.close();
                socket.close(); 
            }

            //serverSocket.close(); dont close the server socket because we want ot keep the server running
        }
        catch(IOException e) // socket problems
        {
            System.out.println(e);
        }
        catch(NumberFormatException e) // port not a number (int)
        {
            System.out.println("First argument must be the port number.");
            System.out.println(USAGE);
        }
        catch(ArrayIndexOutOfBoundsException e) // no port # given
        {
            System.out.println("Need to supply the port number.");
            System.out.println(USAGE);
        }
    } // end main
    public static boolean isBigDecimalNumber(String input)
    {   //this operation kills two birds with one stone :D
        //it checks a bunch fo things like nulll inputs, empty inputs, and commas
        //also heres the documentaiton for .contains() https://docs.oracle.com/javase/8/docs/api/java/lang/String.html#contains-java.lang.CharSequence-
        if(input == null || input.length() == 0 || input.contains(","))
            return false;
        try
        {
            new BigDecimal(input);
            return true;
        }
        catch(NumberFormatException e)
        {
            return false;
        }
    }
    public static String shuffle(String x, String y)
    {
        //this is the shuffle operation its pretty weird so ill explain it
        
        //This logic is responsible for splitting the number into their integer and fractional parts
        //after find the length of the integer and fractional parts, it adds necessary leading 
        String[] xParts = splitNumber(x); //splits x into integer and fraction (decimal parts) 
        String[] yParts = splitNumber(y); //splits y into integer and fraction (decimal parts)
        String xInt = xParts[0]; //integer part of x
        String xFrac = xParts[1]; //fractional part of x
        String yInt = yParts[0]; //integer part of y
        String yFrac = yParts[1]; //fractional part of y


        int maxIntLen = Math.max(xInt.length(), yInt.length()); //find the max length of the integer parts for left padding method
        int maxFracLen = Math.max(xFrac.length(), yFrac.length()); //find the max len of the fractional part for right padding method
        xInt = leftPad(xInt, maxIntLen); //left pad the integer parts with zeros
        yInt = leftPad(yInt, maxIntLen); //left pad the integer parts with zeros
        xFrac = rightPad(xFrac, maxFracLen); //right pad the fractional parts with zeros
        yFrac = rightPad(yFrac, maxFracLen); //right pad the fractional parts with zeros
        String intResult = ""; //result of the integer part
        String fracResult = ""; //result of the fractional part
        int i;
        for(i = 0; i < maxIntLen; i++) //interleave the integer parts
            intResult = intResult + xInt.charAt(i) + yInt.charAt(i);
        for(i = 0; i < maxFracLen; i++) //interleave the fractional parts
            fracResult = fracResult + xFrac.charAt(i) + yFrac.charAt(i);
        if(maxFracLen == 0) //if no decimal return integer only
            return intResult;
        return intResult + "." + fracResult; //otherwise retuen the integer and fractional parts with
    }
    public static String[] splitNumber(String s)
    {
        String t = s; //copy the string s
        int dotPos; //decimal point position
        if(t.startsWith("+") || t.startsWith("-"))
            t = t.substring(1); //check for pos or negative sings
        dotPos = t.indexOf("."); // find the decimal point positon
        if(dotPos < 0) //if no decimal it returns the an empty fractional part
            return new String[] { t, "" };
        return new String[] { t.substring(0, dotPos), t.substring(dotPos + 1) }; //if there is a decimal than it returns the integer and fractional parts
    }

    //these methods below are used to add padding either to leading or traiiling zeros to the integer and fractional parts of the big decimals
    public static String leftPad(String s, int len) //len will always be the maxIntLen
    { //leading zeros for the integer aprt
        String ans = s;
        while(ans.length() < len)
            ans = "0" + ans;//add neccesarry zeros
        return ans;
    }
    public static String rightPad(String s, int len)//len will always be the maxFraclen
    { //trailing zeros for the fractional part
        String ans = s;
        while(ans.length() < len)
            ans = ans + "0"; //add neccesarry zeros
        return ans;
    }
}
 // end qaserver
