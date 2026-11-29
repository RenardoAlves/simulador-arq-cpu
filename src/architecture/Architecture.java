package architecture;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;


import components.Bus;
import components.Demux;
import components.Memory;
import components.Register;
import components.Ula;

public class Architecture {

	private boolean simulation; //this boolean indicates if the execution is done in simulation mode.
	//simulation mode shows the components' status after each instruction


	private boolean halt;
	private Bus extbus1;
	private Bus intbus1;
	private Bus intbus2;
	private Memory memory;
	private Memory statusMemory;
	private int memorySize;
	private Register PC;
	private Register IR;
	private Register REG0;
	private Register REG1;
	private Register REG2;
	private Register REG3;
	private Register StkTOP;
	private Register StkBOT;

	private Register Flags;
	private Ula ula;
	private Demux demux; //only for multiple register purposes

	private ArrayList<String> commandsList;
	private ArrayList<Register> registersList;



	/**
	 * Instanciates all components in this architecture
	 */
	private void componentsInstances() {
		//don't forget the instantiation order
		//buses -> registers -> ula -> memory
		extbus1 = new Bus();
		intbus1 = new Bus();
		intbus2 = new Bus();
		PC = new Register("PC", extbus1, intbus2);
		IR = new Register("IR", extbus1, null);
		REG0 = new Register("REG0", extbus1, intbus1);
		REG1 = new Register("REG1", extbus1, intbus1);
		REG2 = new Register("REG2", extbus1, intbus1);
		REG3 = new Register("REG3", extbus1, intbus1);
		StkTOP = new Register("StkTOP", null, intbus2);
		StkBOT = new Register("StkBOT", null, intbus2);

		Flags = new Register(2, intbus2);
		fillRegistersList();
		ula = new Ula(intbus1, intbus2);
		statusMemory = new Memory(2, extbus1);
		memorySize = 128;
		memory = new Memory(memorySize, extbus1);
		demux = new Demux(); //this bus is used only for multiple register operations

		fillCommandsList();
		//sem variáveis declaradas, a pilha começa na última posição da memória.
		//O carregador (readExec) ajusta isso para logo abaixo das variáveis do programa.
		initStack(memorySize-1);
	}

	/**
	 * Inicializa a pilha vazia: StkBOT e StkTOP apontam para o mesmo endereço.
	 * StkBOT aponta para a posição imediatamente anterior à da última variável alocada.
	 * StkTOP começa igual a StkBOT e é "recuado" a cada call (a pilha cresce para baixo).
	 * Usado na criação da arquitetura e pelo carregador (readExec), como um loader de SO
	 * que prepara o ponteiro de pilha antes de executar o programa.
	 * @param bottom endereço do fundo da pilha
	 */
	public void initStack(int bottom) {
		intbus2.put(bottom);
		StkBOT.internalStore();
		StkTOP.internalStore();
		intbus2.put(0); //deixa o barramento limpo
	}

	/**
	 * This method fills the registers list inserting into them all the registers we have.
	 * IMPORTANT!
	 * The first register to be inserted must be the default RPG
	 */
	private void fillRegistersList() {
		registersList = new ArrayList<Register>();
		registersList.add(REG0);
		registersList.add(REG1);
		registersList.add(REG2);
		registersList.add(REG3);
		registersList.add(PC);
		registersList.add(IR);
		registersList.add(StkTOP);
		registersList.add(StkBOT);
		registersList.add(Flags);
	}

	/**
	 * Constructor that instanciates all components according the architecture diagram
	 */
	public Architecture() {
		componentsInstances();

		//by default, the execution method is never simulation mode
		simulation = false;
	}


	public Architecture(boolean sim) {
		componentsInstances();

		//in this constructor we can set the simoualtion mode on or off
		simulation = sim;
	}



	//getters

	protected Bus getExtbus1() {
		return extbus1;
	}

	protected Bus getIntbus1() {
		return intbus1;
	}

	protected Bus getIntbus2() {
		return intbus2;
	}

	protected Memory getMemory() {
		return memory;
	}

	protected Register getPC() {
		return PC;
	}

	protected Register getIR() {
		return IR;
	}

	protected Register getREG0() {
		return REG0;
	}

	protected Register getREG1() {
		return REG1;
	}

	protected Register getREG2() {
		return REG2;
	}

	protected Register getREG3() {
		return REG3;
	}

	protected Register getStkTOP() {
		return StkTOP;
	}

	protected Register getStkBOT() {
		return StkBOT;
	}

	protected Register getFlags() {
		return Flags;
	}

	protected Ula getUla() {
		return ula;
	}

	public ArrayList<String> getCommandsList() {
		return commandsList;
	}



	//all the microprograms must be impemented here
	//the instructions table is
	/*
	 *
			add addr (rpg <- rpg + addr)
			sub addr (rpg <- rpg - addr)
			jmp addr (pc <- addr)
			jz addr  (se bitZero pc <- addr)
			jn addr  (se bitneg pc <- addr)
			read addr (rpg <- addr)
			store addr  (addr <- rpg)
			ldi x    (rpg <- x. x must be an integer)
			inc    (rpg++)
			move regA regB (regA <- regB)
			moveMemReg mem regA (regA <- memória[mem])
			moveRegMem regA mem (memória[mem] <- regA)
			moveImmReg imm regA (regA <- immediate)
			jnz addr (se última operação = 0 então pc <- addr)   [conforme o enunciado]
			jeq regA regB addr (se regA == regB então pc <- addr)
			jgt regA regB addr (se regA > regB então pc <- addr)
			call addr (push(endereço de retorno); pc <- addr)
			ret (pc <- pop())
	 */

	/**
	 * This method fills the commands list arraylist with all commands used in this architecture
	 */
	protected void fillCommandsList() {
		commandsList = new ArrayList<String>();
		commandsList.add("add");        //0
		commandsList.add("sub");        //1
		commandsList.add("jmp");        //2
		commandsList.add("jz");         //3
		commandsList.add("jn");         //4
		commandsList.add("read");       //5
		commandsList.add("store");      //6
		commandsList.add("ldi");        //7
		commandsList.add("inc");        //8
		commandsList.add("moveRegReg"); //9
		commandsList.add("moveMemReg"); //10
		commandsList.add("moveRegMem"); //11
		commandsList.add("moveImmReg"); //12
		commandsList.add("addRegReg");  //13
		commandsList.add("addMemReg");  //14
		commandsList.add("subRegReg");  //15
		commandsList.add("subMemReg");  //16
		commandsList.add("subRegMem");  //17
		commandsList.add("subImmReg");  //18
		commandsList.add("incReg");  	//19
		commandsList.add("jnz");        //20
		commandsList.add("jeq");        //21
		commandsList.add("jgt");        //22
		commandsList.add("call");       //23
		commandsList.add("ret");        //24
	}


	/**
	 * This method is used after some ULA operations, setting the flags bits according the result.
	 * @param result is the result of the operation
	 * NOT TESTED!!!!!!!
	 */
	private void setStatusFlags(int result) {
		Flags.setBit(0, 0);
		Flags.setBit(1, 0);
		if (result==0) { //bit 0 in flags must be 1 in this case
			Flags.setBit(0,1);
		}
		if (result<0) { //bit 1 in flags must be 1 in this case
			Flags.setBit(1,1);
		}
	}

	/**
	 * This method implements the microprogram for
	 * 					ADD address
	 * In the machine language this command number is 0, and the address is in the position next to him
	 *
	 * where address is a valid position in this memory architecture
	 * The method reads the value from memory (position address) and
	 * performs an add with this value and that one stored in the RPG (the first register in the register list).
	 * The final result must be in RPG (the first register in the register list).
	 * The logic is
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.store() now pc points to the parameter
	 * 6. rpg -> intbus1 //rpg.read() the current rpg value must go to the ula
	 * 7. ula <- intbus1 //ula.store()
	 * 8. pc -> extbus (pc.read())
	 * 9. memory reads from extbus //this forces memory to write the data position in the extbus
	 * 10. memory reads from extbus //this forces memory to write the data value in the extbus
	 * 11. rpg <- extbus (rpg.store())
	 * 12. rpg -> intbus1 (rpg.read())
	 * 13. ula  <- intbus1 //ula.store()
	 * 14. Flags <- zero //the status flags are reset
	 * 15. ula adds
	 * 16. ula -> intbus1 //ula.read()
	 * 17. ChangeFlags //informations about flags are set according the result
	 * 18. rpg <- intbus1 //rpg.store() - the add is complete.
	 * 19. pc -> intbus2 //pc.read() now pc must point the next instruction address
	 * 20. ula <- intbus2 //ula.store()
	 * 21. ula incs
	 * 22. ula -> intbus2 //ula.read()
	 * 23. pc <- intbus2 //pc.store()
	 * end
	 * @param address
	 */
	public void addRegReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		//Aponta o PC para o endereço do primeiro reg na memória
		PC.read();
		memory.read();
		//Coloca o id do registrador no barramento de saída
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		//Aponta para o endereço do segundo reg na memória
		demux.setValue(extbus1.get());
		registersInternalRead();
		//Define o reg que será usado no demultiplexador e coloca o conteúdo desse reg no barramento interno
		ula.store(0);
		//Salva o conteúdo do primeiro reg no regInterno 0 da ULA
		PC.read();
		memory.read();
		//Coloca o id do segundo registrador no barramento de saída
		demux.setValue(extbus1.get());
		registersInternalRead();
		//Define o segundo reg que será usado no demultiplexador e coloca o conteúdo desse segundo reg no barramento interno
		ula.store(1);
		ula.add();
		ula.read(1);
		setStatusFlags(intbus1.get());
		registersInternalStore();
		//Apontar para próxima instrução
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
			
	}
	
	public void addMemReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();//Endereço do param
		memory.read();//Valor do param
		IR.store();
		//Salva o conteúdo da memória no IR para que ele possa ser passado para a ULA em um momento oportuno
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();
		demux.setValue(extbus1.get());
		registersInternalRead();
		ula.store(1);
		IR.read();
		registersStore();
		registersInternalRead();
		ula.store(0);
		ula.add();
		ula.read(1);
		setStatusFlags(intbus1.get());
		registersInternalStore();
		//Apontar para próxima instrução
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		
	}
	public void subRegReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		//Aponta o PC para o endereço do primeiro reg na memória
		PC.read();
		memory.read();
		//Coloca o id do registrador no barramento de saída
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		//Aponta para o endereço do segundo reg na memória
		demux.setValue(extbus1.get());
		registersInternalRead();
		//Define o reg que será usado no demultiplexador e coloca o conteúdo desse reg no barramento interno
		ula.store(0);
		//Salva o conteúdo do primeiro reg no regInterno 0 da ULA
		PC.read();
		memory.read();
		//Coloca o id do segundo registrador no barramento de saída
		demux.setValue(extbus1.get());
		registersInternalRead();
		//Define o segundo reg que será usado no demultiplexador e coloca o conteúdo desse segundo reg no barramento interno
		ula.store(1);
		ula.sub();
		ula.read(1);
		setStatusFlags(intbus1.get());
		registersInternalStore();
		//Apontar para próxima instrução
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
			
	}
	public void subMemReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();//Endereço do param
		memory.read();//Valor do param
		IR.store();
		//Salva o conteúdo da memória no IR para que ele possa ser passado para a ULA em um momento oportuno
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();
		demux.setValue(extbus1.get());
		registersInternalRead();
		ula.store(1);
		IR.read();
		registersStore();
		registersInternalRead();
		ula.store(0);
		ula.sub();
		ula.read(1);
		setStatusFlags(intbus1.get());
		registersInternalStore();
		//Apontar para próxima instrução
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		
	}
	public void subRegMem() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();//Endereço do param
		demux.setValue(extbus1.get());
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();
		memory.read();
		
		registersInternalRead();
		ula.store(0);
		
		registersStore();
		registersInternalRead();
		ula.store(1);
		ula.sub();
		ula.read(1);
		setStatusFlags(intbus1.get());
		registersInternalStore();
		PC.read();
		memory.read();
		memory.store();
		registersRead();
		memory.store();
		ula.read(0);
		registersInternalStore();
		//Devolve o valor para o registrador 
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		//Apontar para próxima instrução
	}
	public void subImmReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();//Valor imadiato no barramento
		IR.store();
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();
		demux.setValue(extbus1.get());
		registersInternalRead();
		ula.store(1);
		IR.read();
		registersStore();
		registersInternalRead();
		ula.store(0);
		ula.sub();
		ula.read(1);
		registersInternalStore();
		setStatusFlags(intbus1.get());
		
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		//Apontar para próxima instrução
	}
	public void incReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		PC.read();
		memory.read();//id do reg no barramento
		demux.setValue(extbus1.get());
		registersInternalRead();
		ula.store(1);
		ula.inc();
		ula.read(1);
		registersInternalStore();
		setStatusFlags(intbus1.get());
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();
		//Apontar para próxima instrução
	}
	
	
	public void add() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the parameter address
		REG0.internalRead();
		ula.store(0); //the rpg value is in ULA (0). This is the first parameter
		PC.read();
		memory.read(); // the parameter is now in the external bus.
		//but the parameter is an address and we need the value
		memory.read(); //now the value is in the external bus
		REG0.store();
		REG0.internalRead();
		ula.store(1); //the rpg value is in ULA (0). This is the second parameter
		ula.add(); //the result is in the second ula's internal register
		ula.internalRead(1);; //the operation result is in the internalbus 2
		setStatusFlags(intbus2.get()); //changing flags due the end of the operation
		REG0.internalStore(); //now the add is complete
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}


	/**
	 * This method implements the microprogram for
	 * 					SUB address
	 * In the machine language this command number is 1, and the address is in the position next to him
	 *
	 * where address is a valid position in this memory architecture
	 * The method reads the value from memory (position address) and
	 * performs an SUB with this value and that one stored in the rpg (the first register in the register list).
	 * The final result must be in RPG (the first register in the register list).
	 * The logic is
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.store() now pc points to the parameter
	 * 6. rpg -> intbus1 //rpg.read() the current rpg value must go to the ula
	 * 7. ula <- intbus1 //ula.store()
	 * 8. pc -> extbus (pc.read())
	 * 9. memory reads from extbus //this forces memory to write the data position in the extbus
	 * 10. memory reads from extbus //this forces memory to write the data value in the extbus
	 * 11. rpg <- extbus (rpg.store())
	 * 12. rpg -> intbus1 (rpg.read())
	 * 13. ula  <- intbus1 //ula.store()
	 * 14. Flags <- zero //the status flags are reset
	 * 15. ula subs
	 * 16. ula -> intbus1 //ula.read()
	 * 17. ChangeFlags //informations about flags are set according the result
	 * 18. rpg <- intbus1 //rpg.store() - the add is complete.
	 * 19. pc -> intbus2 //pc.read() now pc must point the next instruction address
	 * 20. ula <- intbus2 //ula.store()
	 * 21. ula incs
	 * 22. ula -> intbus2 //ula.read()
	 * 23. pc <- intbus2 //pc.store()
	 * end
	 * @param address
	 */
	public void sub() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the parameter address
		REG0.internalRead();
		ula.store(0); //the rpg value is in ULA (0). This is the first parameter
		PC.read();
		memory.read(); // the parameter is now in the external bus.
		//but the parameter is an address and we need the value
		memory.read(); //now the value is in the external bus
		REG0.store();
		REG0.internalRead();
		ula.store(1); //the rpg value is in ULA (0). This is the second parameter
		ula.sub(); //the result is in the second ula's internal register
		ula.internalRead(1);; //the operation result is in the internalbus 2
		setStatusFlags(intbus2.get()); //changing flags due the end of the operation
		REG0.internalStore(); //now the sub is complete
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/**
	 * This method implements the microprogram for
	 * 					JMP address
	 * In the machine language this command number is 2, and the address is in the position next to him
	 *
	 * where address is a valid position in this memory architecture (where the PC is redirecto to)
	 * The method reads the value from memory (position address) and
	 * inserts it into the PC register.
	 * So, the program is deviated
	 * The logic is
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.store() now pc points to the parameter
	 * 6. pc -> extbus //pc.read()
	 * 7. memory reads from extbus //this forces memory to write the data position in the extbus
	 * 8. pc <- extbus //pc.store() //pc was pointing to another part of the memory
	 * end
	 * @param address
	 */
	public void jmp() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the parameter address
		PC.read();
		memory.read();
		PC.store();
	}

	/**
	 * This method implements the microprogram for
	 * 					JZ address
	 * In the machine language this command number is 3, and the address is in the position next to him
	 *
	 * where address is a valid position in this memory architecture (where
	 * the PC is redirected to, but only in the case the ZERO bit in Flags is 1)
	 * The method reads the value from memory (position address) and
	 * inserts it into the PC register if the ZERO bit in Flags register is setted.
	 * So, the program is deviated conditionally
	 * The logic is
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.internalstore() now pc points to the parameter
	 * 6. pc -> extbus1 //pc.read() now the parameter address is in the extbus1
	 * 7. Memory -> extbus1 //memory.read() the address (if jn) is in external bus 1
	 * 8. statusMemory(1)<- extbus1 // statusMemory.storeIn1()
	 * 9. ula incs
	 * 10. ula -> intbus2 //ula.read()
	 * 11. PC <- intbus2 // PC.internalStore() PC is now pointing to next instruction
	 * 12. PC -> extbus1 // PC.read() the next instruction address is in the extbus
	 * 13. statusMemory(0)<- extbus1 // statusMemory.storeIn0()
	 * 14. Flags(bitZero) -> extbus1 //the ZERO bit is in the external bus
	 * 15. statusMemory <- extbus // the status memory returns the correct address according the ZERO bit
	 * 16. PC <- extbus1 // PC stores the new address where the program is redirected to
	 * end
	 * @param address
	 */
	public void jz() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();//now PC points to the parameter address
		PC.read();
		memory.read();// now the parameter value (address of the jz) is in the external bus
		statusMemory.storeIn1(); //the address is in position 1 of the status memory
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();//now PC points to the next instruction
		PC.read();//now the bus has the next istruction address
		statusMemory.storeIn0(); //the address is in the position 0 of the status memory
		extbus1.put(Flags.getBit(0)); //the ZERO bit is in the external bus
		statusMemory.read(); //gets the correct address (next instruction or parameter address)
		PC.store(); //stores into PC
	}

	/**
	 * This method implements the microprogram for
	 * 					jn address
	 * In the machine language this command number is 4, and the address is in the position next to him
	 *
	 * where address is a valid position in this memory architecture (where
	 * the PC is redirected to, but only in the case the NEGATIVE bit in Flags is 1)
	 * The method reads the value from memory (position address) and
	 * inserts it into the PC register if the NEG bit in Flags register is setted.
	 * So, the program is deviated conditionally
	 * The logic is
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.internalstore() now pc points to the parameter
	 * 6. pc -> extbus1 //pc.read() now the parameter address is in the extbus1
	 * 7. Memory -> extbus1 //memory.read() the address (if jn) is in external bus 1
	 * 8. statusMemory(1)<- extbus1 // statusMemory.storeIn1()
	 * 9. ula incs
	 * 10. ula -> intbus2 //ula.read()
	 * 11. PC <- intbus2 // PC.internalStore() PC is now pointing to next instruction
	 * 12. PC -> extbus1 // PC.read() the next instruction address is in the extbus
	 * 13. statusMemory(0)<- extbus1 // statusMemory.storeIn0()
	 * 14. Flags(bitNEGATIVE) -> extbus1 //the NEGATIVE bit is in the external bus
	 * 15. statusMemory <- extbus // the status memory returns the correct address according the ZERO bit
	 * 16. PC <- extbus1 // PC stores the new address where the program is redirected to
	 * end
	 * @param address
	 */
	public void jn() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();//now PC points to the parameter address
		PC.read();
		memory.read();// now the parameter value (address of the jz) is in the external bus
		statusMemory.storeIn1(); //the address is in position 1 of the status memory
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();//now PC points to the next instruction
		PC.read();//now the bus has the next istruction address
		statusMemory.storeIn0(); //the address is in the position 0 of the status memory
		extbus1.put(Flags.getBit(1)); //the ZERO bit is in the external bus
		statusMemory.read(); //gets the correct address (next instruction or parameter address)
		PC.store(); //stores into PC
	}

	/**
	 * This method implements the microprogram for
	 * 					read address
	 * In the machine language this command number is 5, and the address is in the position next to him
	 *
	 * where address is a valid position in this memory architecture
	 * The method reads the value from memory (position address) and
	 * inserts it into the RPG register (the first register in the register list)
	 * The logic is
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.store() now pc points to the parameter
	 * 6. pc -> extbus //(pc.read())the address where is the position to be read is now in the external bus
	 * 7. memory reads from extbus //this forces memory to write the address in the extbus
	 * 8. memory reads from extbus //this forces memory to write the stored data in the extbus
	 * 9. RPG <- extbus //the data is read
	 * 10. pc -> intbus2 //pc.read() now pc must point the next instruction address
	 * 11. ula <- intbus2 //ula.store()
	 * 12. ula incs
	 * 13. ula -> intbus2 //ula.read()
	 * 14. pc <- intbus2 //pc.store()
	 * end
	 * @param address
	 */
	public void read() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the parameter address
		PC.read();
		memory.read(); // the address is now in the external bus.
		memory.read(); // the data is now in the external bus.
		REG0.store();
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/**
	 * This method implements the microprogram for
	 * 					store address
	 * In the machine language this command number is 6, and the address is in the position next to him
	 *
	 * where address is a valid position in this memory architecture
	 * The method reads the value from RPG (the first register in the register list) and
	 * inserts it into the memory (position address)
	 * The logic is
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.store() now pc points to the parameter
	 * 6. pc -> extbus //(pc.read())the parameter address is the external bus
	 * 7. memory reads // memory reads the data in the parameter address.
	 * 					// this data is the address where the RPG value must be stores
	 * 8. memory stores //memory reads the address and wait for the value
	 * 9. RPG -> Externalbus //RPG.read()
	 * 10. memory stores //memory receives the value and stores it
	 * 11. pc -> intbus2 //pc.read() now pc must point the next instruction address
	 * 12. ula <- intbus2 //ula.store()
	 * 13. ula incs
	 * 14. ula -> intbus2 //ula.read()
	 * 15. pc <- intbus2 //pc.store()
	 * end
	 * @param address
	 */
	public void store() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the parameter address
		PC.read();
		memory.read();   //the parameter address (pointing to the addres where data must be stored
		//is now in externalbus1
		memory.store(); //the address is in the memory. Now we must to send the data
		REG0.read();
		memory.store(); //the data is now stored
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/**
	 * This method implements the microprogram for
	 * 					ldi immediate
	 * In the machine language this command number is 7, and the immediate value
	 *        is in the position next to him
	 *
	 * The method moves the value (parameter) into the internalbus1 and the RPG
	 * (the first register in the register list) consumes it
	 * The logic is
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.store() now pc points to the parameter
	 * 6. pc -> extbus //(pc.read())the address where is the position to be read is now in the external bus
	 * 7. memory reads from extbus //this forces memory to write the stored data in the extbus
	 * 8. RPG <- extbus //rpg.store()
	 * 9. 10. pc -> intbus2 //pc.read() now pc must point the next instruction address
	 * 10. ula <- intbus2 //ula.store()
	 * 11. ula incs
	 * 12. ula -> intbus2 //ula.read()
	 * 13. pc <- intbus2 //pc.store()
	 * end
	 * @param address
	 */
	public void ldi() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the parameter address
		PC.read();
		memory.read(); // the immediate is now in the external bus.
		REG0.store();   //RPG receives the immediate
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/**
	 * This method implements the microprogram for
	 * 					inc
	 * In the machine language this command number is 8
	 *
	 * The method moves the value in rpg (the first register in the register list)
	 *  into the ula and performs an inc method
	 * 		-> inc works just like add rpg (the first register in the register list)
	 *         with the mumber 1 stored into the memory
	 * 		-> however, inc consumes lower amount of cycles
	 *
	 * The logic is
	 *
	 * 1. rpg -> intbus1 //rpg.read()
	 * 2. ula  <- intbus1 //ula.store()
	 * 3. Flags <- zero //the status flags are reset
	 * 4. ula incs
	 * 5. ula -> intbus1 //ula.read()
	 * 6. ChangeFlags //informations about flags are set according the result
	 * 7. rpg <- intbus1 //rpg.store()
	 * 8. pc -> intbus2 //pc.read() now pc must point the next instruction address
	 * 9. ula <- intbus2 //ula.store()
	 * 10. ula incs
	 * 11. ula -> intbus2 //ula.read()
	 * 12. pc <- intbus2 //pc.store()
	 * end
	 * @param address
	 */
	public void inc() {
		REG0.internalRead();
		ula.store(1);
		ula.inc();
		ula.read(1);
		setStatusFlags(intbus1.get());
		REG0.internalStore();
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/**
	 * This method implements the microprogram for
	 * 					move <reg1> <reg2>
	 * In the machine language this command number is 9
	 *
	 * The method reads the two register ids (<reg1> and <reg2>) from the memory, in positions just after the command, and
	 * copies the value from the <reg1> register to the <reg2> register
	 *
	 * 1. pc -> intbus2 //pc.read()
	 * 2. ula <-  intbus2 //ula.store()
	 * 3. ula incs
	 * 4. ula -> intbus2 //ula.read()
	 * 5. pc <- intbus2 //pc.store() now pc points to the first parameter
	 * 6. pc -> extbus //(pc.read())the address where is the position to be read is now in the external bus
	 * 7. memory reads from extbus //this forces memory to write the parameter (first regID) in the extbus
	 * 8. pc -> intbus2 //pc.read() //getting the second parameter
	 * 9. ula <-  intbus2 //ula.store()
	 * 10. ula incs
	 * 11. ula -> intbus2 //ula.read()
	 * 12. pc <- intbus2 //pc.store() now pc points to the second parameter
	 * 13. demux <- extbus //now the register to be operated is selected
	 * 14. registers -> intbus1 //this performs the internal reading of the selected register
	 * 15. PC -> extbus (pc.read())the address where is the position to be read is now in the external bus
	 * 16. memory reads from extbus //this forces memory to write the parameter (second regID) in the extbus
	 * 17. demux <- extbus //now the register to be operated is selected
	 * 18. registers <- intbus1 //thid rerforms the external reading of the register identified in the extbus
	 * 19. 10. pc -> intbus2 //pc.read() now pc must point the next instruction address
	 * 20. ula <- intbus2 //ula.store()
	 * 21. ula incs
	 * 22. ula -> intbus2 //ula.read()
	 * 23. pc <- intbus2 //pc.store()
	 *
	 */
	public void moveRegReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the first parameter (the first reg id)
		PC.read();
		memory.read(); // the first register id is now in the external bus.
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the second parameter (the second reg id)
		demux.setValue(extbus1.get()); //points to the correct register
		registersInternalRead(); //starts the read from the register identified into demux bus
		PC.read();
		memory.read(); // the second register id is now in the external bus.
		demux.setValue(extbus1.get());//points to the correct register
		registersInternalStore(); //performs an internal store for the register identified into demux bus
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/**
	 * This method implements the microprogram for
	 * 					move <mem> %<regA>
	 * In the machine language this command number is 10
	 *
	 * Copies the value from memory[mem] into register <regA>
	 */
	public void moveMemReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the first parameter (<mem>)
		PC.read();
		memory.read(); //the memory address <mem> is now in the external bus
		memory.read(); //the value stored at memória[mem] is now in the external bus
		statusMemory.storeIn0(); //saves the memory value temporarily in statusMemory[0]
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the second parameter (%<regA>)
		PC.read();
		memory.read(); //the destination register id is now in the external bus
		demux.setValue(extbus1.get()); //points to the destination register
		extbus1.put(0);
		statusMemory.read(); //places the saved memory value back into the external bus
		registersStore(); //stores the value into the selected register
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/**
	 * This method implements the microprogram for
	 * 					move %<regA> <mem>
	 * In the machine language this command number is 11
	 *
	 * Copies the value from register <regA> into memory[mem]
	 */
	public void moveRegMem() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the first parameter (%<regA>)
		PC.read();
		memory.read(); //the source register id is now in the external bus
		demux.setValue(extbus1.get()); //points to the source register
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the second parameter (<mem>)
		PC.read();
		memory.read(); //the destination memory address <mem> is now in the external bus
		memory.store(); //first store: defines the target address in memory
		registersRead(); //places the value of the selected register into the external bus
		memory.store(); //second store: writes the value into memória[mem]
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/**
	 * This method implements the microprogram for
	 * 					move imm %<regA>
	 * In the machine language this command number is 12
	 *
	 * Loads the immediate value (imm) into register <regA>
	 */
	public void moveImmReg() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the first parameter (imm)
		PC.read();
		memory.read(); //the immediate value is now in the external bus
		statusMemory.storeIn0(); //saves the immediate value temporarily in statusMemory[0]
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the second parameter (%<regA>)
		PC.read();
		memory.read(); //the destination register id is now in the external bus
		demux.setValue(extbus1.get()); //points to the destination register
		extbus1.put(0);
		statusMemory.read(); //places the saved immediate value back into the external bus
		registersStore(); //stores the immediate value into the selected register
		PC.internalRead(); //we need to make PC points to the next instruction address
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore(); //now PC points to the next instruction. We go back to the FETCH status.
	}

	/*
	 * =====================================================================
	 *                       DESVIOS E PILHA
	 * =====================================================================
	 * Nenhum microprograma abaixo usa if, for, while ou chamada de função de
	 * software: são apenas sequências de operações sobre os componentes.
	 * As decisões condicionais usam a memória de status (2 posições):
	 *   - os dois destinos possíveis são gravados nas posições 0 e 1;
	 *   - o bit de Flags (0 ou 1) é colocado no extbus1 e escolhe a posição;
	 *   - o valor escolhido vai para o PC (ou para onde for necessário).
	 * Flags: bit 0 = ZERO, bit 1 = NEGATIVO.
	 */

	/**
	 * This method implements the microprogram for
	 * 					jnz <mem>
	 * In the machine language this command number is 20, and the address is in the position next to him
	 *
	 * Semântica (conforme o enunciado): se a última operação deu 0 então PC <- mem.
	 * Ou seja, desvia quando o bit ZERO de Flags vale 1.
	 * (Se o professor confirmar que jnz é "desvia se NÃO zero", basta trocar
	 * storeIn1/storeIn0 de lugar nos passos 8 e 13.)
	 *
	 * 1. pc -> intbus2 //PC.internalRead()
	 * 2. ula(1) <- intbus2 //ula.internalStore(1)
	 * 3. ula incs
	 * 4. ula(1) -> intbus2 //ula.internalRead(1)
	 * 5. pc <- intbus2 //PC.internalStore() now PC points to the parameter
	 * 6. pc -> extbus1 //PC.read()
	 * 7. memory -> extbus1 //memory.read() the target address is in the external bus
	 * 8. statusMemory(1) <- extbus1 //target: used when ZERO = 1
	 * 9. ula incs //ula(1) = parameter address + 1
	 * 10. ula(1) -> intbus2 //ula.internalRead(1)
	 * 11. pc <- intbus2 //PC.internalStore() now PC points to the next instruction
	 * 12. pc -> extbus1 //PC.read()
	 * 13. statusMemory(0) <- extbus1 //next instruction: used when ZERO = 0
	 * 14. Flags(ZERO) -> extbus1
	 * 15. statusMemory -> extbus1 //statusMemory.read() returns the address chosen by the flag
	 * 16. pc <- extbus1 //PC.store()
	 */
	public void jnz() {
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para o parâmetro (endereço alvo)
		PC.read();
		memory.read();                 //extbus1 <- endereço alvo
		statusMemory.storeIn1();       //posição 1 (ZERO=1): desvia para o alvo
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para a próxima instrução
		PC.read();                     //extbus1 <- próxima instrução
		statusMemory.storeIn0();       //posição 0 (ZERO=0): segue em frente
		extbus1.put(Flags.getBit(0));  //o bit ZERO seleciona a posição da memória de status
		statusMemory.read();           //extbus1 <- endereço escolhido
		PC.store();                    //PC <- endereço escolhido
	}

	/**
	 * This method implements the microprogram for
	 * 					jeq %<regA> %<regB> <mem>
	 * In the machine language this command number is 21.
	 * The parameters (regA id, regB id and mem) are in the 3 positions next to him.
	 *
	 * Se RegA == RegB então PC <- mem; senão PC aponta para a próxima instrução.
	 * A comparação é feita pela ULA: RegA - RegB. Se o resultado é 0, o bit ZERO
	 * de Flags vale 1 e seleciona o alvo na memória de status.
	 * Os registradores RegA e RegB NÃO são alterados. Flags fica com o resultado
	 * de RegA - RegB (como uma instrução de comparação).
	 *
	 * 1-5. PC++ (PC aponta para o 1º parâmetro: id de RegA)
	 * 6. pc -> extbus1; memory -> extbus1 //id de RegA no barramento externo
	 * 7. demux <- extbus1 //seleciona RegA
	 * 8. RegA -> intbus1 //registersInternalRead()
	 * 9. ula(0) <- intbus1 //ula.store(0)
	 * 10-14. PC++ (PC aponta para o 2º parâmetro: id de RegB)
	 * 15. pc -> extbus1; memory -> extbus1 //id de RegB
	 * 16. demux <- extbus1 //seleciona RegB
	 * 17. RegB -> intbus1
	 * 18. ula(1) <- intbus1
	 * 19. ula subs //ula(1) <- RegA - RegB
	 * 20. ula(1) -> intbus1
	 * 21. ChangeFlags //ZERO = 1 se RegA == RegB
	 * 22-26. PC++ (PC aponta para o 3º parâmetro: endereço alvo)
	 * 27. pc -> extbus1; memory -> extbus1 //endereço alvo
	 * 28. statusMemory(1) <- extbus1
	 * 29. ula incs; ula(1) -> intbus2; pc <- intbus2 //PC aponta para a próxima instrução
	 * 30. pc -> extbus1; statusMemory(0) <- extbus1
	 * 31. Flags(ZERO) -> extbus1; statusMemory -> extbus1; pc <- extbus1
	 */
	public void jeq() {
		//1º parâmetro: id de RegA
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para o id de RegA
		PC.read();
		memory.read();                 //extbus1 <- id de RegA
		demux.setValue(extbus1.get()); //seleciona RegA
		registersInternalRead();       //intbus1 <- RegA
		ula.store(0);                  //ULA(0) <- RegA
		//2º parâmetro: id de RegB
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para o id de RegB
		PC.read();
		memory.read();                 //extbus1 <- id de RegB
		demux.setValue(extbus1.get()); //seleciona RegB
		registersInternalRead();       //intbus1 <- RegB
		ula.store(1);                  //ULA(1) <- RegB
		//comparação
		ula.sub();                     //ULA(1) <- RegA - RegB
		ula.read(1);                   //intbus1 <- RegA - RegB
		setStatusFlags(intbus1.get()); //ZERO = 1 se RegA == RegB
		//3º parâmetro: endereço alvo
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para o endereço alvo
		PC.read();
		memory.read();                 //extbus1 <- endereço alvo
		statusMemory.storeIn1();       //posição 1 (ZERO=1, iguais): desvia
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para a próxima instrução
		PC.read();
		statusMemory.storeIn0();       //posição 0 (ZERO=0, diferentes): segue
		extbus1.put(Flags.getBit(0));  //o bit ZERO seleciona a posição
		statusMemory.read();           //extbus1 <- endereço escolhido
		PC.store();                    //PC <- endereço escolhido
	}

	/**
	 * This method implements the microprogram for
	 * 					jgt %<regA> %<regB> <mem>
	 * In the machine language this command number is 22.
	 * The parameters (regA id, regB id and mem) are in the 3 positions next to him.
	 *
	 * Se RegA > RegB então PC <- mem; senão PC aponta para a próxima instrução.
	 * Ideia: RegA > RegB  <=>  RegB - RegA < 0. Então a ULA calcula RegB - RegA
	 * e o bit NEGATIVO de Flags seleciona o alvo na memória de status.
	 * Como a ULA faz ULA(1) <- ULA(0) - ULA(1), precisamos de RegB em ULA(0) e RegA em ULA(1).
	 * RegA é lido primeiro e guardado em ULA(0) (ULA(1) é usada para incrementar o PC);
	 * depois ele é copiado de ULA(0) para ULA(1) pelo intbus1, liberando ULA(0) para RegB.
	 * Os registradores RegA e RegB NÃO são alterados. Flags fica com o resultado de RegB - RegA.
	 *
	 * 1-5. PC++ (PC aponta para o id de RegA)
	 * 6. pc -> extbus1; memory -> extbus1; demux <- extbus1 //seleciona RegA
	 * 7. RegA -> intbus1; ula(0) <- intbus1
	 * 8-12. PC++ (PC aponta para o id de RegB)
	 * 13. pc -> extbus1; memory -> extbus1; demux <- extbus1 //seleciona RegB
	 * 14. ula(0) -> intbus1; ula(1) <- intbus1 //ULA(1) <- RegA
	 * 15. RegB -> intbus1; ula(0) <- intbus1 //ULA(0) <- RegB
	 * 16. ula subs //ULA(1) <- RegB - RegA
	 * 17. ula(1) -> intbus1; ChangeFlags //NEGATIVO = 1 se RegA > RegB
	 * 18-22. PC++ (PC aponta para o endereço alvo)
	 * 23. pc -> extbus1; memory -> extbus1; statusMemory(1) <- extbus1
	 * 24. ula incs; ula(1) -> intbus2; pc <- intbus2 //próxima instrução
	 * 25. pc -> extbus1; statusMemory(0) <- extbus1
	 * 26. Flags(NEGATIVO) -> extbus1; statusMemory -> extbus1; pc <- extbus1
	 */
	public void jgt() {
		//1º parâmetro: id de RegA
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para o id de RegA
		PC.read();
		memory.read();                 //extbus1 <- id de RegA
		demux.setValue(extbus1.get()); //seleciona RegA
		registersInternalRead();       //intbus1 <- RegA
		ula.store(0);                  //ULA(0) <- RegA (guardado temporariamente)
		//2º parâmetro: id de RegB
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para o id de RegB
		PC.read();
		memory.read();                 //extbus1 <- id de RegB
		demux.setValue(extbus1.get()); //seleciona RegB
		ula.read(0);                   //intbus1 <- RegA
		ula.store(1);                  //ULA(1) <- RegA
		registersInternalRead();       //intbus1 <- RegB
		ula.store(0);                  //ULA(0) <- RegB
		//comparação
		ula.sub();                     //ULA(1) <- RegB - RegA
		ula.read(1);                   //intbus1 <- RegB - RegA
		setStatusFlags(intbus1.get()); //NEGATIVO = 1 se RegA > RegB
		//3º parâmetro: endereço alvo
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para o endereço alvo
		PC.read();
		memory.read();                 //extbus1 <- endereço alvo
		statusMemory.storeIn1();       //posição 1 (NEGATIVO=1, RegA > RegB): desvia
		ula.inc();
		ula.internalRead(1);
		PC.internalStore();            //PC aponta para a próxima instrução
		PC.read();
		statusMemory.storeIn0();       //posição 0 (NEGATIVO=0): segue
		extbus1.put(Flags.getBit(1));  //o bit NEGATIVO seleciona a posição
		statusMemory.read();           //extbus1 <- endereço escolhido
		PC.store();                    //PC <- endereço escolhido
	}

	/**
	 * This method implements the microprogram for
	 * 					call <mem>
	 * In the machine language this command number is 23, and the address is in the position next to him
	 *
	 * Faz push(endereço de retorno) e desvia para mem.
	 * O endereço de retorno é o da instrução imediatamente posterior ao call (PC + 2).
	 * push: memória[StkTOP] <- retorno; em seguida StkTOP é "recuado" uma posição (StkTOP - 1).
	 *
	 * Detalhes de hardware:
	 *  - StkTOP só está ligado ao intbus2 e a memória só ao extbus1. O único componente
	 *    ligado aos dois é o PC, então o PC é usado como "ponte" para levar StkTOP até a memória.
	 *    Por isso, o endereço do parâmetro e o de retorno ficam guardados nos registradores
	 *    internos da ULA enquanto o PC é usado como ponte.
	 *  - A ULA não tem decremento. StkTOP - 1 é feito como StkTOP - (StkTOP - StkTOP + 1),
	 *    usando só sub e inc: ULA(0)=ULA(1)=StkTOP; sub -> 0; inc -> 1; sub -> StkTOP - 1.
	 *  - call não altera Flags.
	 *
	 * 1. pc -> intbus2; ula(1) <- intbus2; ula incs; ula(1) -> intbus2; pc <- intbus2 //PC aponta para o parâmetro (p)
	 * 2. ula(0) <- intbus2 //ULA(0) guarda p
	 * 3. ula incs //ULA(1) <- p + 1 = endereço de retorno
	 * 4. StkTOP -> intbus2; pc <- intbus2; pc -> extbus1 //StkTOP no extbus1
	 * 5. memory stores //memória recebe o endereço StkTOP e aguarda o dado
	 * 6. ula(1) -> intbus2; pc <- intbus2; pc -> extbus1 //retorno no extbus1
	 * 7. memory stores //memória[StkTOP] <- retorno (push)
	 * 8. ula(0) -> intbus2; pc <- intbus2; pc -> extbus1 //p no extbus1
	 * 9. memory -> extbus1 //endereço alvo
	 * 10. pc <- extbus1 //PC <- alvo (desvio)
	 * 11. StkTOP -> intbus2; ula(0) <- intbus2; ula(1) <- intbus2
	 * 12. ula subs (0); ula incs (1); ula subs (StkTOP - 1)
	 * 13. ula(1) -> intbus2; StkTOP <- intbus2 //StkTOP recuado
	 */
	public void call() {
		//PC aponta para o parâmetro e o endereço dele (p) fica guardado em ULA(0)
		PC.internalRead();
		ula.internalStore(1);
		ula.inc();
		ula.internalRead(1);           //intbus2 <- p
		PC.internalStore();            //PC <- p
		ula.internalStore(0);          //ULA(0) <- p
		//endereço de retorno
		ula.inc();                     //ULA(1) <- p + 1 = endereço de retorno
		//push: memória[StkTOP] <- endereço de retorno
		StkTOP.internalRead();         //intbus2 <- StkTOP
		PC.internalStore();            //PC <- StkTOP (PC usado como ponte intbus2 -> extbus1)
		PC.read();                     //extbus1 <- StkTOP
		memory.store();                //memória aguarda o dado para a posição StkTOP
		ula.internalRead(1);           //intbus2 <- endereço de retorno
		PC.internalStore();            //PC <- endereço de retorno
		PC.read();                     //extbus1 <- endereço de retorno
		memory.store();                //memória[StkTOP] <- endereço de retorno
		//desvio: PC <- memória[p]
		ula.internalRead(0);           //intbus2 <- p
		PC.internalStore();            //PC <- p
		PC.read();                     //extbus1 <- p
		memory.read();                 //extbus1 <- memória[p] = endereço da sub-rotina
		PC.store();                    //PC <- endereço da sub-rotina
		//StkTOP <- StkTOP - 1 (a ULA não tem dec: StkTOP - (StkTOP - StkTOP + 1))
		StkTOP.internalRead();         //intbus2 <- StkTOP
		ula.internalStore(0);          //ULA(0) <- StkTOP
		ula.internalStore(1);          //ULA(1) <- StkTOP
		ula.sub();                     //ULA(1) <- StkTOP - StkTOP = 0
		ula.inc();                     //ULA(1) <- 1
		ula.sub();                     //ULA(1) <- StkTOP - 1
		ula.internalRead(1);           //intbus2 <- StkTOP - 1
		StkTOP.internalStore();        //StkTOP recuado uma posição
	}

	/**
	 * This method implements the microprogram for
	 * 					ret
	 * In the machine language this command number is 24. It has no parameters.
	 *
	 * PC <- pop(): StkTOP é avançado uma posição e o conteúdo dessa posição vai para o PC.
	 * Se StkTOP == StkBOT a pilha está vazia: nesse caso ret não desempilha nada
	 * (StkTOP não muda) e o PC simplesmente aponta para a próxima instrução.
	 *
	 * Como não existe "if", o teste de pilha vazia é feito pela ULA (StkBOT - StkTOP) e
	 * o bit ZERO de Flags escolhe, na memória de status, entre os dois casos.
	 * São feitas duas seleções: uma para o novo StkTOP e outra para o novo PC.
	 * Efeito colateral: Flags fica com o resultado de StkBOT - StkTOP
	 * (ZERO=1 se a pilha estava vazia; ZERO=0 e NEGATIVO=0 num ret normal).
	 *
	 * 1. StkBOT -> intbus2; ula(0) <- intbus2
	 * 2. StkTOP -> intbus2; ula(1) <- intbus2
	 * 3. ula subs; ula(1) -> intbus1; ChangeFlags //ZERO = 1 se a pilha está vazia
	 * 4. pc -> intbus2; ula(1) <- intbus2; ula incs; ula(1) -> intbus2; ula(0) <- intbus2 //ULA(0) <- PC + 1
	 * 5. StkTOP -> intbus2; pc <- intbus2; pc -> extbus1; statusMemory(1) <- extbus1 //vazia: StkTOP não muda
	 * 6. ula(1) <- intbus2; ula incs; ula(1) -> intbus2; pc <- intbus2; pc -> extbus1
	 * 7. statusMemory(0) <- extbus1 //não vazia: StkTOP + 1
	 * 8. Flags(ZERO) -> extbus1; statusMemory -> extbus1; pc <- extbus1
	 * 9. pc -> intbus2; StkTOP <- intbus2 //StkTOP atualizado
	 * 10. pc -> extbus1; memory -> extbus1; statusMemory(0) <- extbus1 //não vazia: memória[StkTOP]
	 * 11. ula(0) -> intbus2; pc <- intbus2; pc -> extbus1; statusMemory(1) <- extbus1 //vazia: PC + 1
	 * 12. Flags(ZERO) -> extbus1; statusMemory -> extbus1; pc <- extbus1 //PC <- destino
	 */
	public void ret() {
		//teste de pilha vazia: StkBOT - StkTOP == 0 ?
		StkBOT.internalRead();         //intbus2 <- StkBOT
		ula.internalStore(0);          //ULA(0) <- StkBOT
		StkTOP.internalRead();         //intbus2 <- StkTOP
		ula.internalStore(1);          //ULA(1) <- StkTOP
		ula.sub();                     //ULA(1) <- StkBOT - StkTOP
		ula.read(1);                   //intbus1 <- StkBOT - StkTOP
		setStatusFlags(intbus1.get()); //ZERO = 1 se a pilha está vazia
		//guarda o endereço da próxima instrução (PC + 1) em ULA(0)
		PC.internalRead();             //intbus2 <- PC
		ula.internalStore(1);          //ULA(1) <- PC
		ula.inc();                     //ULA(1) <- PC + 1
		ula.internalRead(1);           //intbus2 <- PC + 1
		ula.internalStore(0);          //ULA(0) <- PC + 1
		//seleção 1: novo StkTOP
		StkTOP.internalRead();         //intbus2 <- StkTOP
		PC.internalStore();            //PC <- StkTOP (ponte intbus2 -> extbus1)
		PC.read();                     //extbus1 <- StkTOP
		statusMemory.storeIn1();       //posição 1 (vazia): StkTOP não muda
		ula.internalStore(1);          //ULA(1) <- StkTOP
		ula.inc();                     //ULA(1) <- StkTOP + 1
		ula.internalRead(1);           //intbus2 <- StkTOP + 1
		PC.internalStore();            //PC <- StkTOP + 1
		PC.read();                     //extbus1 <- StkTOP + 1
		statusMemory.storeIn0();       //posição 0 (não vazia): StkTOP avança
		extbus1.put(Flags.getBit(0));  //o bit ZERO seleciona a posição
		statusMemory.read();           //extbus1 <- novo StkTOP
		PC.store();                    //PC <- novo StkTOP
		PC.internalRead();             //intbus2 <- novo StkTOP
		StkTOP.internalStore();        //StkTOP atualizado
		//seleção 2: novo PC
		PC.read();                     //extbus1 <- StkTOP
		memory.read();                 //extbus1 <- memória[StkTOP] = endereço de retorno
		statusMemory.storeIn0();       //posição 0 (não vazia): volta para o endereço de retorno
		ula.internalRead(0);           //intbus2 <- PC + 1
		PC.internalStore();            //PC <- PC + 1
		PC.read();                     //extbus1 <- PC + 1
		statusMemory.storeIn1();       //posição 1 (vazia): segue para a próxima instrução
		extbus1.put(Flags.getBit(0));  //o bit ZERO seleciona a posição
		statusMemory.read();           //extbus1 <- endereço escolhido
		PC.store();                    //PC <- endereço escolhido
	}


	public ArrayList<Register> getRegistersList() {
		return registersList;
	}

	/**
	 * This method performs an (external) read from a register into the register list.
	 * The register id must be in the demux bus
	 */
	private void registersRead() {
		registersList.get(demux.getValue()).read();
	}

	/**
	 * This method performs an (internal) read from a register into the register list.
	 * The register id must be in the demux bus
	 */
	private void registersInternalRead() {
		registersList.get(demux.getValue()).internalRead();;
	}

	/**
	 * This method performs an (external) store toa register into the register list.
	 * The register id must be in the demux bus
	 */
	private void registersStore() {
		registersList.get(demux.getValue()).store();
	}

	/**
	 * This method performs an (internal) store toa register into the register list.
	 * The register id must be in the demux bus
	 */
	private void registersInternalStore() {
		registersList.get(demux.getValue()).internalStore();;
	}



	/**
	 * This method reads an entire file in machine code and
	 * stores it into the memory
	 * NOT TESTED
	 * @param filename
	 * @throws IOException
	 */
	public void readExec(String filename) throws IOException {
		BufferedReader br = new BufferedReader(new
				FileReader(filename+".dxf"));
		String linha;
		ArrayList<Integer> words = new ArrayList<Integer>();
		while ((linha = br.readLine()) != null) {
			linha = linha.trim();
			if (!linha.isEmpty())
				words.add(Integer.parseInt(linha));
		}
		br.close();
		//O montador grava, logo depois do -1 (fim do programa), o endereço do fundo da pilha
		//(primeira posição livre abaixo das variáveis). O carregador usa esse valor para
		//inicializar StkBOT e StkTOP, e ele não é copiado para a memória.
		//Executáveis sem essa linha continuam funcionando (pilha começa no fim da memória).
		int n = words.size();
		if ((n >= 2) && (words.get(n-2) == -1) && (words.get(n-1) >= 0)) {
			initStack(words.get(n-1));
			words.remove(n-1);
		}
		int i=0;
		for (int w : words) {
			extbus1.put(i);
			memory.store();
			extbus1.put(w);
			memory.store();
			i++;
		}
	}

	/**
	 * This method executes a program that is stored in the memory
	 */
	public void controlUnitEexec() {
		halt = false;
		while (!halt) {
			fetch();
			decodeExecute();
		}

	}


	/**
	 * This method implements The decode proccess,
	 * that is to find the correct operation do be executed
	 * according the command.
	 * And the execute proccess, that is the execution itself of the command
	 */
	private void decodeExecute() {
		IR.read(); //the instruction is in extbus1
		int command = extbus1.get();
		simulationDecodeExecuteBefore(command);
		switch (command) {
			case 0:
				add();
				break;
			case 1:
				sub();
				break;
			case 2:
				jmp();
				break;
			case 3:
				jz();
				break;
			case 4:
				jn();
				break;
			case 5:
				read();
				break;
			case 6:
				store();
				break;
			case 7:
				ldi();
				break;
			case 8:
				inc();
				break;
			case 9:
				moveRegReg();
				break;
			case 10:
				moveMemReg();
				break;
			case 11:
				moveRegMem();
				break;
			case 12:
				moveImmReg();
				break;
			case 13:
				addRegReg();
				break;
			case 14:
				addMemReg();
				break;
			case 15:
				subRegReg();
				break;
			case 16:
				subMemReg();
				break;
			case 17:
				subRegMem();
				break;
			case 18:
				subImmReg();
				break;
			case 19:
				incReg();
				break;
			case 20:
				jnz();
				break;
			case 21:
				jeq();
				break;
			case 22:
				jgt();
				break;
			case 23:
				call();
				break;
			case 24:
				ret();
				break;
			default:
				halt = true;
				break;
		}
		if (simulation)
			simulationDecodeExecuteAfter();
	}

	/**
	 * This method is used to show the components status in simulation conditions
	 * NOT TESTED
	 * @param command
	 */
	private void simulationDecodeExecuteBefore(int command) {
		System.out.println("----------BEFORE Decode and Execute phases--------------");
		String instruction;
		int parameter = 0;
		for (Register r:registersList) {
			System.out.println(r.getRegisterName()+": "+r.getData());
		}
		if (command !=-1)
			instruction = commandsList.get(command);
		else
			instruction = "END";
		if (hasOperands(instruction)) {
			parameter = memory.getDataList()[PC.getData()+1];
			System.out.println("Instruction: "+instruction+" "+parameter);
		}
		else
			System.out.println("Instruction: "+instruction);
		if ("read".equals(instruction))
			System.out.println("memory["+parameter+"]="+memory.getDataList()[parameter]);

	}

	/**
	 * This method is used to show the components status in simulation conditions
	 * NOT TESTED
	 */
	private void simulationDecodeExecuteAfter() {
		String instruction;
		System.out.println("-----------AFTER Decode and Execute phases--------------");
		System.out.println("Internal Bus 1: "+intbus1.get());
		System.out.println("Internal Bus 2: "+intbus2.get());
		System.out.println("External Bus 1: "+extbus1.get());
		for (Register r:registersList) {
			System.out.println(r.getRegisterName()+": "+r.getData());
		}
		Scanner entrada = new Scanner(System.in);
		System.out.println("Press <Enter>");
		String mensagem = entrada.nextLine();
	}

	/**
	 * This method uses PC to find, in the memory,
	 * the command code that must be executed.
	 * This command must be stored in IR
	 * NOT TESTED!
	 */
	private void fetch() {
		PC.read();
		memory.read();
		IR.store();
		simulationFetch();
	}

	/**
	 * This method is used to show the components status in simulation conditions
	 * NOT TESTED!!!!!!!!!
	 */
	private void simulationFetch() {
		if (simulation) {
			System.out.println("-------Fetch Phase------");
			System.out.println("PC: "+PC.getData());
			System.out.println("IR: "+IR.getData());
		}
	}

	/**
	 * This method is used to show in a correct way the operands (if there is any) of instruction,
	 * when in simulation mode
	 * NOT TESTED!!!!!
	 * @param instruction
	 * @return
	 */
	private boolean hasOperands(String instruction) {
		if ("inc".equals(instruction)) //inc has no operands
			return false;
		else if ("ret".equals(instruction)) //ret has no operands
			return false;
		else
			return true;
	}

	/**
	 * This method returns the amount of positions allowed in the memory
	 * of this architecture
	 * NOT TESTED!!!!!!!
	 * @return
	 */
	public int getMemorySize() {
		return memorySize;
	}

	public static void main(String[] args) throws IOException {
		Architecture arch = new Architecture(true);
		//o nome do executável pode ser passado como argumento (sem o .dxf); padrão: program
		String filename = "program";
		if (args.length > 0)
			filename = args[0];
		arch.readExec(filename);
		arch.controlUnitEexec();
	}


}