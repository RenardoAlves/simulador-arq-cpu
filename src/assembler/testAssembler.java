package assembler;

import static org.junit.Assert.*;

import java.util.ArrayList;

import org.junit.Test;

public class testAssembler {

	@Test
	public void testProccessCommand() {
		
		/*
		 *  we must to test if the assembler generates correct sequence lines
		 *  of object program for all of these commands
				Code	Command		arg
				0		add 		addr (rpg0 <- rpg0 + addr)
				1		sub 		addr (rpg0 <- rpg0 - addr)
				2		jmp 		addr (pc <- addr)
				3		jz 			addr  (se bitZero pc <- addr)
				4		jn 			addr  (se bitneg pc <- addr)
				5		read 		addr (rrpg0pg <- addr)
				6		store 		addr  (addr <- rpg0)
				7		ldi 		x (rpg0 <- x. x must be an integer)
				8		inc    		(rpg0++)
				9       move        %regA %regB (regA <- regB)
		 */
		Assembler ass = new Assembler();
		String commandLine[] = new String[3];
		ArrayList<String> returnedObj = new ArrayList<>();
		
		//first test: add
		commandLine[0] = "add";
		commandLine[1] = "variable";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("0", returnedObj.get(0)); //the add code is 0
		assertEquals("&variable", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size()); //only two lines: the command and the address
		
		//second test: sub
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "sub";
		commandLine[1] = "variable";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("1", returnedObj.get(0)); //the add code is 0
		assertEquals("&variable", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size()); //only two lines: the command and the address
		
		//third test: jmp
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "jmp";
		commandLine[1] = "label";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("2", returnedObj.get(0)); //the add code is 0
		assertEquals("&label", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size()); //only two lines: the command and the address
		
		//fourth test: jz
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "jz";
		commandLine[1] = "label";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("3", returnedObj.get(0)); //the add code is 0
		assertEquals("&label", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size()); //only two lines: the command and the address
		
		//fifth test: jn
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "jn";
		commandLine[1] = "label";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("4", returnedObj.get(0)); //the add code is 0
		assertEquals("&label", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size()); //only two lines: the command and the address
		
		//sixth test: read
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "read";
		commandLine[1] = "address";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("5", returnedObj.get(0)); //the add code is 0
		assertEquals("&address", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size()); //only two lines: the command and the address
		
		//seventh test: store
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "store";
		commandLine[1] = "address";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("6", returnedObj.get(0)); //the add code is 0
		assertEquals("&address", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size()); //only two lines: the command and the address
		
		//eighth test: ldi
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "ldi";
		commandLine[1] = "40";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("7", returnedObj.get(0)); //the add code is 0
		assertEquals("40", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size()); //only two lines: the command and the immediate
		
		//nineth test: inc
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "inc";
		commandLine[1] = "address";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("8", returnedObj.get(0)); //the add code is 0
		assertEquals(1, ass.getObjProgram().size()); //only one lines: the command and no parameters
		
		//tenth test: move %regA %regB
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "move";
		commandLine[1] = "%REG0";
		commandLine[2] = "%REG1";
		ass.proccessCommand(commandLine);
		returnedObj = ass.getObjProgram();
		assertEquals("9", returnedObj.get(0)); //the move %regA %regB code is 9
		assertEquals("%REG0", ass.getObjProgram().get(1));
		assertEquals("%REG1", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size()); //only two lines: the command and the address
		
		//final test: a small program
		//testing the following lines
		//sub adr1
		//add adr2
		//jmp label1
		//inc
		//jn label2
		//ldi 86
		//move %REG0 %REG1
		//read adr3
		//let's start!!!
		returnedObj = new ArrayList<>();
		ass = new Assembler();
		commandLine = new String[3];
		commandLine[0] = "sub";
		commandLine[1] = "adr1";
		ass.proccessCommand(commandLine);
		commandLine[0] = "add";
		commandLine[1] = "adr2";
		ass.proccessCommand(commandLine);
		commandLine[0] = "jmp";
		commandLine[1] = "label1";
		ass.proccessCommand(commandLine);
		commandLine[0] = "inc";
		ass.proccessCommand(commandLine);
		commandLine[0] = "jn";
		commandLine[1] = "label2";
		ass.proccessCommand(commandLine);
		commandLine[0] = "ldi";
		commandLine[1] = "86";
		ass.proccessCommand(commandLine);
		commandLine[0] = "move";
		commandLine[1] = "%REG0";
		commandLine[2] = "%REG1";
		ass.proccessCommand(commandLine);
		commandLine[0] = "read";
		commandLine[1] = "adr3";
		ass.proccessCommand(commandLine);
		//now, getting the object program
		returnedObj = ass.getObjProgram();
		assertEquals(16, returnedObj.size()); //the object program must have 16 lines
		
		assertEquals("1", returnedObj.get(0)); //the code of sub is 1
		assertEquals("&adr1", returnedObj.get(1)); //the parameter
		
		assertEquals("0", returnedObj.get(2)); //the code of add is 0
		assertEquals("&adr2", returnedObj.get(3)); //the parameter
		
		assertEquals("2", returnedObj.get(4)); //the code of jmp is 2
		assertEquals("&label1", returnedObj.get(5)); //the parameter
		
		assertEquals("8", returnedObj.get(6)); //the code of inc is 8
		
		assertEquals("4", returnedObj.get(7)); //the code of jn is 4
		assertEquals("&label2", returnedObj.get(8)); //the parameter
		
		assertEquals("7", returnedObj.get(9)); //the code of ldi is 7
		assertEquals("86", returnedObj.get(10)); //the parameter
		
		assertEquals("9", returnedObj.get(11)); //the code of moveRegReg is 9
		assertEquals("%REG0", returnedObj.get(12)); //the parameter
		assertEquals("%REG1", returnedObj.get(13)); //the parameter
		
		assertEquals("5", returnedObj.get(14)); //the code of read is 5
		assertEquals("&adr3", returnedObj.get(15)); //the parameter
	}

	@Test
	public void testParse() {
		Assembler ass = new Assembler();
		ArrayList<String> returnedObj = new ArrayList<>();
		ArrayList<String> sourceProgram = new ArrayList<>();
		
		//inserting the following program
		/*
		 * var1
		 * var2
		 * var3
		 * ldi 10
		 * store var3
		 * ldi 2
		 * store var2
		 * ldi 0
		 * store var1
		 * label:
		 * read var1
		 * add var2
		 * store var1
		 * move %REG1 %REG0
		 * sub var3
		 * jn label
		 */
		sourceProgram.add("var1");
		sourceProgram.add("var2");
		sourceProgram.add("var3");
		sourceProgram.add("ldi 10");
		sourceProgram.add("store var3");
		sourceProgram.add("ldi 2");
		sourceProgram.add("store var2");
		sourceProgram.add("ldi 0");
		sourceProgram.add("store var1");
		sourceProgram.add("label:");
		sourceProgram.add("read var1");
		sourceProgram.add("add var2");
		sourceProgram.add("store var1");
		sourceProgram.add("move %REG1 %REG0");
		sourceProgram.add("sub var3");
		sourceProgram.add("jn label");
		
		//now we can generate the object program
		ass.setLines(sourceProgram);
		ass.parse();
		returnedObj = ass.getObjProgram();
		
		//testing
		assertEquals(25, returnedObj.size());
		
		//checking line by line
		assertEquals("7", returnedObj.get(0)); //the code of ldi is 7
		assertEquals("10", returnedObj.get(1)); //the parameter
		
		assertEquals("6", returnedObj.get(2)); //the code of store is 6
		assertEquals("&var3", returnedObj.get(3)); //the parameter
		
		assertEquals("7", returnedObj.get(4)); //the code of ldi is 7
		assertEquals("2", returnedObj.get(5)); //the parameter
		
		assertEquals("6", returnedObj.get(6)); //the code of store is 6
		assertEquals("&var2", returnedObj.get(7)); //the parameter
		
		assertEquals("7", returnedObj.get(8)); //the code of ldi is 7
		assertEquals("0", returnedObj.get(9)); //the parameter
		
		assertEquals("6", returnedObj.get(10)); //the code of store is 6
		assertEquals("&var1", returnedObj.get(11)); //the parameter
		
		assertEquals("5", returnedObj.get(12)); //the code of read is 5
		assertEquals("&var1", returnedObj.get(13)); //the parameter
		
		assertEquals("0", returnedObj.get(14)); //the code of add is 0
		assertEquals("&var2", returnedObj.get(15)); //the parameter
		
		assertEquals("6", returnedObj.get(16)); //the code of store is 6
		assertEquals("&var1", returnedObj.get(17)); //the parameter
		
		assertEquals("9", returnedObj.get(18)); //the code of moveRegReg is 9
		assertEquals("%REG1", returnedObj.get(19)); //the parameter
		assertEquals("%REG0", returnedObj.get(20)); //the parameter
		
		assertEquals("1", returnedObj.get(21)); //the code of sub is 1
		assertEquals("&var3", returnedObj.get(22)); //the parameter
		
		assertEquals("4", returnedObj.get(23)); //the code of jn is 4
		assertEquals("&label", returnedObj.get(24)); //the parameter
		
		//now, checking if the label "label" was inserted, pointing to the position 12
		//the line 'read var1' is just after the label
		//once the command was inserted in the position 12, the label must 
		//be pointing to the position 12
		assertTrue(ass.getLabels().contains("label"));
		assertEquals(1, ass.getLabels().size());
		assertEquals(1, ass.getLabelsAddresses().size());
		assertEquals(0, ass.getLabels().indexOf("label"));
		assertEquals(12, (int) ass.getLabelsAddresses().get(0));
		
		//checking if all variables are stored in variables collection
		assertEquals("var1", ass.getVariables().get(0));
		assertEquals("var2", ass.getVariables().get(1));
		assertEquals("var3", ass.getVariables().get(2));
	}

	@Test
	public void testReplaceVariable() {
		
		Assembler ass = new Assembler();
		ArrayList<String> sampleexec = new ArrayList<>();
		
		//creating a fictional exec program with some variables
		sampleexec.add("9");
		sampleexec.add("&var1"); //var1 in the position 1
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("&var2"); //var2 in the position 5
		sampleexec.add("9");
		sampleexec.add("&var1"); //var1 in the position 7
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("&var3"); //var3 in the position 10
		sampleexec.add("9");
		sampleexec.add("&var3"); //var3 in the position 12
		sampleexec.add("9");
		sampleexec.add("&var1"); //var1 in the position 14
		
		//inserting this arraylist into the execprogram collections
		ass.setExecProgram(sampleexec);
		
		//now the test!
		//var1 must be replaced by position 100
		//var2 must be replaced by  position 99
		//var2 must be replaced by  position 98
		
		ass.replaceVariable("var1", 100);
		ass.replaceVariable("var2", 99);
		ass.replaceVariable("var3", 98);
		
		//getting the positions 
		//var1 is now the address 100. It must be found in positions 1, 7 and 14 
		assertEquals("100", ass.getExecProgram().get(1));
		assertEquals("100", ass.getExecProgram().get(7));
		assertEquals("100", ass.getExecProgram().get(14));
		
		//var2 is now the address 99. It must be found in positions 5 
		assertEquals("99", ass.getExecProgram().get(5));
		
		//var3 is now the address 98. It must be found in positions 10 and 12
		assertEquals("98", ass.getExecProgram().get(10));
		assertEquals("98", ass.getExecProgram().get(12));
		
	}
	
	@Test
	public void testReplaceLabels() {
		Assembler ass = new Assembler();
		ArrayList<String> sampleexec = new ArrayList<>();
		
		//creating a fictional exec program with some labels
		sampleexec.add("9");
		sampleexec.add("&label1"); //label1 in the position 1
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("&label2"); //label2 in the position 5
		sampleexec.add("9");
		sampleexec.add("&label1"); //label1 in the position 7
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("&label3"); //label3 in the position 10
		sampleexec.add("9");
		sampleexec.add("&label3"); //label3 in the position 12
		sampleexec.add("9");
		sampleexec.add("&label1"); //label1 in the position 14

		//inserting the labels
		ass.getLabels().add("label1");
		ass.getLabels().add("label2");
		ass.getLabels().add("label3");

		//and inserting the label addresses
		ass.getLabelsAddresses().add(17); //label 1 means position 17
		ass.getLabelsAddresses().add(42); //label 1 means position 42
		ass.getLabelsAddresses().add(63); //label 1 means position 63
		
		
		//inserting this arraylist we made above into the execprogram collections
		ass.setExecProgram(sampleexec);
		
		
		//now the test!
		ass.replaceLabels();
		//label1 (now refering to position 17) in positions 10 and 12
		assertEquals("17", ass.getExecProgram().get(1));
		assertEquals("17", ass.getExecProgram().get(7));
		assertEquals("17", ass.getExecProgram().get(14));
		
		//label2 (now refering to position 42) in positions 5
		assertEquals("42", ass.getExecProgram().get(5));
		
		//label3 (now refering to position 63) in positions 1, 7 and 14
		assertEquals("63", ass.getExecProgram().get(10));
		assertEquals("63", ass.getExecProgram().get(12));
	}

	@Test
	public void testReplaceAllVariables() {
		Assembler ass = new Assembler();
		ArrayList<String> sampleexec = new ArrayList<>();
		
		//creating a fictional exec program with some variables
		sampleexec.add("9");
		sampleexec.add("&var1"); //var1 in the position 1
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("&var2"); //var2 in the position 5
		sampleexec.add("9");
		sampleexec.add("&var1"); //var1 in the position 7
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("&var3"); //var3 in the position 10
		sampleexec.add("9");
		sampleexec.add("&var3"); //var3 in the position 12
		sampleexec.add("9");
		sampleexec.add("&var1"); //var1 in the position 14
		
		//inserting this arraylist into the execprogram collections
		ass.setExecProgram(sampleexec);
		
		//now inserting variables
		ass.getVariables().add("var1");
		ass.getVariables().add("var2");
		ass.getVariables().add("var3");
		
		//in this architecture, the memory size is 128
		//so, var1 must be replaced by 127, var2 by 126 and var3 by 125
		ass.replaceAllVariables();
		//var1 (now 127) is in lines 5, 7 and 14
		assertEquals("127", ass.getExecProgram().get(1));
		assertEquals("127", ass.getExecProgram().get(7));
		assertEquals("127", ass.getExecProgram().get(14));
		
		//var2 (now 126) is in line 5
		assertEquals("126", ass.getExecProgram().get(5));
		
		//var3 (now 125) is in lines 10 and 12
		assertEquals("125", ass.getExecProgram().get(10));
		assertEquals("125", ass.getExecProgram().get(12));
	}
	
	@Test
	public void testReplaceRegisters() {
		
		Assembler ass = new Assembler();
		ArrayList<String> sampleexec = new ArrayList<>();
		
		//creating a fictional exec program with some registers
		sampleexec.add("9");
		sampleexec.add("%REG1"); //reg1 in the position 1
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("%PC"); //pc is in position 4
		sampleexec.add("9");
		sampleexec.add("%REG0"); //reg0 is in position 6
		sampleexec.add("9");
		sampleexec.add("9");
		sampleexec.add("%IR"); //ir in the position 9
		sampleexec.add("9");
		sampleexec.add("%REG0"); //reg0 in the position 11
		sampleexec.add("9");
		sampleexec.add("%REG1"); //reg1 in the position 13
		
		//inserting this arraylist into the execprogram collections
		ass.setExecProgram(sampleexec);
		
		//now the test!
		//REG0 must be replaced by 0 
		//REG1 must be replaced by 1
		//PC must be replaced by 4
		//IR must be replaced by 5
		
		ass.replaceRegisters();
		
		//getting the positions 
		//reg0 is now the number 0. It must be found in positions 6 and 11
		assertEquals("0", ass.getExecProgram().get(6));
		assertEquals("0", ass.getExecProgram().get(11));
		
		//reg1 is now the number 1. It must be found in positions 1 and 13 
		assertEquals("1", ass.getExecProgram().get(1));
		assertEquals("1", ass.getExecProgram().get(13));
		
		//pc is now the number 4. It must be found in position 4 
		assertEquals("4", ass.getExecProgram().get(4));

		//ir is now the number 5. It must be found in position 9 
		assertEquals("5", ass.getExecProgram().get(9));
		

		
	}
	
	@Test
	public void testCheckLabels() {
		Assembler ass = new Assembler();
		ArrayList<String> sampleexec = new ArrayList<>();
		
		//creating a fictional exec program with some variables
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&label1"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&label2"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&var1"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&label3"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&label3"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&var1"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&label1"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&var2"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&var1"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&label3"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&var3"); 
		ass.getObjProgram().add("9");
		ass.getObjProgram().add("&label1"); 
		
		
		//case 1: some labels are not found
		
						//inserting the labels
						ass.getLabels().add("label1");
						ass.getLabels().add("label2");
						//label 3 is missing
						

								
						//now inserting variables
						ass.getVariables().add("var1");
						ass.getVariables().add("var2");
						ass.getVariables().add("var3");

		
						assertFalse(ass.checkLabels());

						
		//case 2: some variables are not found
						
						ass.getLabels().clear();
						ass.getVariables().clear();


						//inserting the labels
						ass.getLabels().add("label1");
						ass.getLabels().add("label2");
						ass.getLabels().add("label3");
				
								
						//now inserting variables
						ass.getVariables().add("var1");
						ass.getVariables().add("var2");
						//var3 is missing
		
						assertFalse(ass.checkLabels());
						
		//case 3: all variables and labels are found
						
						ass.getLabels().clear();
						ass.getVariables().clear();


						//inserting the labels
						ass.getLabels().add("label1");
						ass.getLabels().add("label2");
						ass.getLabels().add("label3");
				
								
						//now inserting variables
						ass.getVariables().add("var1");
						ass.getVariables().add("var2");
						ass.getVariables().add("var3");
		
						assertTrue(ass.checkLabels());
		
	}
	
	
	@Test
	public void testMoveFormats() {
		Assembler ass = new Assembler();
		String commandLine[] = new String[3];

		// moveMemReg: move x %REG0 (opcode 10)
		commandLine[0] = "move";
		commandLine[1] = "x";
		commandLine[2] = "%REG0";
		ass.proccessCommand(commandLine);
		assertEquals("10", ass.getObjProgram().get(0));
		assertEquals("&x", ass.getObjProgram().get(1));
		assertEquals("%REG0", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// moveRegMem: move %REG1 x (opcode 11)
		ass = new Assembler();
		commandLine[0] = "move";
		commandLine[1] = "%REG1";
		commandLine[2] = "x";
		ass.proccessCommand(commandLine);
		assertEquals("11", ass.getObjProgram().get(0));
		assertEquals("%REG1", ass.getObjProgram().get(1));
		assertEquals("&x", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// moveImmReg: move 5 %REG2 (opcode 12)
		ass = new Assembler();
		commandLine[0] = "move";
		commandLine[1] = "5";
		commandLine[2] = "%REG2";
		ass.proccessCommand(commandLine);
		assertEquals("12", ass.getObjProgram().get(0));
		assertEquals("5", ass.getObjProgram().get(1));
		assertEquals("%REG2", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// moveImmReg with negative immediate: move -3 %REG3 (opcode 12)
		ass = new Assembler();
		commandLine[0] = "move";
		commandLine[1] = "-3";
		commandLine[2] = "%REG3";
		ass.proccessCommand(commandLine);
		assertEquals("12", ass.getObjProgram().get(0));
		assertEquals("-3", ass.getObjProgram().get(1));
		assertEquals("%REG3", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// parse + variable/register replacement
		ass = new Assembler();
		ArrayList<String> lines = new ArrayList<>();
		lines.add("a");
		lines.add("move 5 %REG0");
		lines.add("move %REG0 a");
		lines.add("move a %REG1");
		ass.setLines(lines);
		ass.parse();
		ass.setExecProgram((ArrayList<String>) ass.getObjProgram().clone());
		ass.replaceAllVariables();
		ass.replaceRegisters();
		assertEquals("12", ass.getExecProgram().get(0));
		assertEquals("5", ass.getExecProgram().get(1));
		assertEquals("0", ass.getExecProgram().get(2));
		assertEquals("11", ass.getExecProgram().get(3));
		assertEquals("0", ass.getExecProgram().get(4));
		assertEquals("127", ass.getExecProgram().get(5));
		assertEquals("10", ass.getExecProgram().get(6));
		assertEquals("127", ass.getExecProgram().get(7));
		assertEquals("1", ass.getExecProgram().get(8));
	}

	@Test
	public void testMathAndIncFormats() {
		Assembler ass = new Assembler();

		// addRegReg: add %REG0 %REG1 (opcode 13)
		ass.proccessCommand(new String[] { "add", "%REG0", "%REG1" });
		assertEquals("13", ass.getObjProgram().get(0));
		assertEquals("%REG0", ass.getObjProgram().get(1));
		assertEquals("%REG1", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// addMemReg: add x %REG0 (opcode 14)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "add", "x", "%REG0" });
		assertEquals("14", ass.getObjProgram().get(0));
		assertEquals("&x", ass.getObjProgram().get(1));
		assertEquals("%REG0", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// subRegReg: sub %REG1 %REG0 (opcode 15)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "sub", "%REG1", "%REG0" });
		assertEquals("15", ass.getObjProgram().get(0));
		assertEquals("%REG1", ass.getObjProgram().get(1));
		assertEquals("%REG0", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// subMemReg: sub x %REG0 (opcode 16)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "sub", "x", "%REG0" });
		assertEquals("16", ass.getObjProgram().get(0));
		assertEquals("&x", ass.getObjProgram().get(1));
		assertEquals("%REG0", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// subRegMem: sub %REG0 x (opcode 17)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "sub", "%REG0", "x" });
		assertEquals("17", ass.getObjProgram().get(0));
		assertEquals("%REG0", ass.getObjProgram().get(1));
		assertEquals("&x", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// subImmReg: sub 5 %REG0 (opcode 18)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "sub", "5", "%REG0" });
		assertEquals("18", ass.getObjProgram().get(0));
		assertEquals("5", ass.getObjProgram().get(1));
		assertEquals("%REG0", ass.getObjProgram().get(2));
		assertEquals(3, ass.getObjProgram().size());

		// incReg: inc %REG0 (opcode 19)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "inc", "%REG0" });
		assertEquals("19", ass.getObjProgram().get(0));
		assertEquals("%REG0", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size());
	}

	@Test
	public void testJumpAndStackFormats() {
		Assembler ass = new Assembler();

		// jnz label (opcode 20)
		ass.proccessCommand(new String[] { "jnz", "fim" });
		assertEquals("20", ass.getObjProgram().get(0));
		assertEquals("&fim", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size());

		// jeq %REG0 %REG1 label (opcode 21)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "jeq", "%REG0", "%REG1", "iguais" });
		assertEquals("21", ass.getObjProgram().get(0));
		assertEquals("%REG0", ass.getObjProgram().get(1));
		assertEquals("%REG1", ass.getObjProgram().get(2));
		assertEquals("&iguais", ass.getObjProgram().get(3));
		assertEquals(4, ass.getObjProgram().size());

		// jgt %REG2 %REG3 label (opcode 22)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "jgt", "%REG2", "%REG3", "maior" });
		assertEquals("22", ass.getObjProgram().get(0));
		assertEquals("%REG2", ass.getObjProgram().get(1));
		assertEquals("%REG3", ass.getObjProgram().get(2));
		assertEquals("&maior", ass.getObjProgram().get(3));
		assertEquals(4, ass.getObjProgram().size());

		// call label (opcode 23)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "call", "rotina" });
		assertEquals("23", ass.getObjProgram().get(0));
		assertEquals("&rotina", ass.getObjProgram().get(1));
		assertEquals(2, ass.getObjProgram().size());

		// ret (opcode 24, no parameters)
		ass = new Assembler();
		ass.proccessCommand(new String[] { "ret" });
		assertEquals("24", ass.getObjProgram().get(0));
		assertEquals(1, ass.getObjProgram().size());
	}

	@Test
	public void testJumpAndStackParse() {
		// parse + replacement of variables, labels and registers
		Assembler ass = new Assembler();
		ArrayList<String> lines = new ArrayList<>();
		lines.add("a");                       // variable a -> 127
		lines.add("b");                       // variable b -> 126
		lines.add("call rotina");             // 0-1
		lines.add("jeq %REG0 %REG1 fim");     // 2-5
		lines.add("jgt %REG1 %REG0 fim");     // 6-9
		lines.add("jnz fim");                 // 10-11
		lines.add("rotina:");                 // rotina -> 12
		lines.add("ret");                     // 12
		lines.add("fim:");                    // fim -> 13
		ass.setLines(lines);
		ass.parse();
		ass.setExecProgram((ArrayList<String>) ass.getObjProgram().clone());
		ass.replaceAllVariables();
		ass.replaceLabels();
		ass.replaceRegisters();
		String expected[] = { "23", "12",
				"21", "0", "1", "13",
				"22", "1", "0", "13",
				"20", "13",
				"24" };
		assertEquals(expected.length, ass.getExecProgram().size());
		for (int i = 0; i < expected.length; i++)
			assertEquals(expected[i], ass.getExecProgram().get(i));

		// 2 variables (127 and 126): the stack bottom is the position just before the last variable
		assertEquals(125, ass.calculateStackBottom());
	}

	@Test
	public void testStackBottomWithoutVariables() {
		Assembler ass = new Assembler();
		ArrayList<String> lines = new ArrayList<>();
		lines.add("ret");
		ass.setLines(lines);
		ass.parse();
		assertEquals(127, ass.calculateStackBottom());
	}

	//@Test
	public void testRead() {
		fail("Not yet implemented");
	}
}
