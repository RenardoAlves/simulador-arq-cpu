package architecture;

import static org.junit.Assert.*;

import java.io.IOException;
import java.util.ArrayList;

import org.junit.Test;

import components.Memory;

public class TestArchitecture {
	
	//uncomment the anotation below to run the architecture showing components status
	//@Test
	public void testShowComponentes() {

		//a complete test (for visual purposes only).
		//a single code as follows
//		ldi 2
//		store 40
//		ldi -4
//		point:
//		store 41  //mem[41]=-4 (then -3, -2, -1, 0)
//		read 40
//		add 40    //mem[40] + mem[40]
//		store 40  //result must be in 40
//		read 41
//		inc
//		jn point
//		end
		
		Architecture arch = new Architecture(true);
		arch.getMemory().getDataList()[0]=7;
		arch.getMemory().getDataList()[1]=2;
		arch.getMemory().getDataList()[2]=6;
		arch.getMemory().getDataList()[3]=40;
		arch.getMemory().getDataList()[4]=7;
		arch.getMemory().getDataList()[5]=-4;
		arch.getMemory().getDataList()[6]=6;
		arch.getMemory().getDataList()[7]=41;
		arch.getMemory().getDataList()[8]=5;
		arch.getMemory().getDataList()[9]=40;
		arch.getMemory().getDataList()[10]=0;
		arch.getMemory().getDataList()[11]=40;
		arch.getMemory().getDataList()[12]=6;
		arch.getMemory().getDataList()[13]=40;
		arch.getMemory().getDataList()[14]=5;
		arch.getMemory().getDataList()[15]=41;
		arch.getMemory().getDataList()[16]=8;
		arch.getMemory().getDataList()[17]=4;
		arch.getMemory().getDataList()[18]=6;
		arch.getMemory().getDataList()[19]=-1;
		arch.getMemory().getDataList()[40]=0;
		arch.getMemory().getDataList()[41]=0;
		//now the program and the variables are stored. we can run
		arch.controlUnitEexec();
		
	}

	@Test
	public void testAdd() {
		Architecture arch = new Architecture();
		//storing the number 5 in position 40
		arch.getExtbus1().put(40);
		arch.getMemory().store();
		arch.getExtbus1().put(5);
		arch.getMemory().store();
		
		//moreover, the number 40 must be in the position next to PC. (to perform add 40)
		//in this test, PC will point to 10 and the 40 will be in the position 11
		arch.getExtbus1().put(11);
		arch.getMemory().store();
		arch.getExtbus1().put(40); //40 is in position 11
		arch.getMemory().store();
		arch.getExtbus1().put(10);
		arch.getPC().store();      //PC points to position 10
		
		//storing the number 8 in the RPG
		arch.getExtbus1().put(8);
		arch.getREG0().store();
		//now we can perform the add method. 
		//we will add the number 5 (stored in the 40th position in the memory) 
		//with the number 8 (already stored in the rgp)
		//result must be into rpg
		//pc must be two positions ahead the original one
		arch.add();
		arch.getREG0().read();
		//the bus must contains the number 13
		assertEquals(13, arch.getExtbus1().get());
		//the flags bits 0 and 1 must be 0
		assertEquals(0, arch.getFlags().getBit(0));
		assertEquals(0, arch.getFlags().getBit(1));
		//PC must be pointing to 12
		arch.getPC().read();
		assertEquals(12, arch.getExtbus1().get());

	}
	
	@Test
	public void testAddRegReg() {
		// 5 (reg0) + 8 (reg1) = 13 em reg1; reg0 nao muda
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 1;
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(8);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.addRegReg();
		arch.getRegistersList().get(1).read();
		assertEquals(13, arch.getExtbus1().get());   // registrador 1
		arch.getRegistersList().get(0).read();
		assertEquals(5, arch.getExtbus1().get());   // registrador 0
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testAddRegRegZero() {
		// -5 (reg0) + 5 (reg1) = 0 em reg1; flag zero ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 1;
		arch.getExtbus1().put(-5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.addRegReg();
		arch.getRegistersList().get(1).read();
		assertEquals(0, arch.getExtbus1().get());   // registrador 1
		assertEquals(1, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testAddRegRegNegativo() {
		// -3 (reg0) + 1 (reg1) = -2 em reg1; flag negativo ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 1;
		arch.getExtbus1().put(-3);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(1);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.addRegReg();
		arch.getRegistersList().get(1).read();
		assertEquals(-2, arch.getExtbus1().get());   // registrador 1
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testAddRegRegInvertido() {
		// add %reg1 %reg0: o destino e o segundo parametro (reg0)
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 1;
		arch.getMemory().getDataList()[12] = 0;
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(8);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.addRegReg();
		arch.getRegistersList().get(0).read();
		assertEquals(13, arch.getExtbus1().get());   // registrador 0
		arch.getRegistersList().get(1).read();
		assertEquals(8, arch.getExtbus1().get());   // registrador 1
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testAddMemReg() {
		// 5 (mem[40]) + 8 (reg0) = 13 em reg0; a memoria nao muda
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 40;
		arch.getMemory().getDataList()[12] = 0;
		arch.getMemory().getDataList()[40] = 5;   // memoria[40]
		arch.getExtbus1().put(8);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.addMemReg();
		arch.getRegistersList().get(0).read();
		assertEquals(13, arch.getExtbus1().get());   // registrador 0
		assertEquals(5, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testAddMemRegZero() {
		// 5 (mem[40]) + (-5) (reg0) = 0; flag zero ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 40;
		arch.getMemory().getDataList()[12] = 0;
		arch.getMemory().getDataList()[40] = 5;   // memoria[40]
		arch.getExtbus1().put(-5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.addMemReg();
		arch.getRegistersList().get(0).read();
		assertEquals(0, arch.getExtbus1().get());   // registrador 0
		assertEquals(5, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(1, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testAddMemRegNegativo() {
		// -9 (mem[40]) + 4 (reg0) = -5; flag negativo ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 40;
		arch.getMemory().getDataList()[12] = 0;
		arch.getMemory().getDataList()[40] = -9;   // memoria[40]
		arch.getExtbus1().put(4);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.addMemReg();
		arch.getRegistersList().get(0).read();
		assertEquals(-5, arch.getExtbus1().get());   // registrador 0
		assertEquals(-9, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testAddMemRegOutroRegistrador() {
		// destino reg1: reg0 nao pode ser alterado
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 40;
		arch.getMemory().getDataList()[12] = 1;
		arch.getMemory().getDataList()[40] = 5;   // memoria[40]
		arch.getExtbus1().put(100);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(8);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.addMemReg();
		arch.getRegistersList().get(1).read();
		assertEquals(13, arch.getExtbus1().get());   // registrador 1
		arch.getRegistersList().get(0).read();
		assertEquals(100, arch.getExtbus1().get());   // registrador 0
		assertEquals(5, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubRegReg() {
		// 5 (reg0) - 8 (reg1) = -3 em reg1; reg0 nao muda
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 1;
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(8);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.subRegReg();
		arch.getRegistersList().get(1).read();
		assertEquals(-3, arch.getExtbus1().get());   // registrador 1
		arch.getRegistersList().get(0).read();
		assertEquals(5, arch.getExtbus1().get());   // registrador 0
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubRegRegZero() {
		// 5 (reg0) - 5 (reg1) = 0 em reg1; flag zero ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 1;
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.subRegReg();
		arch.getRegistersList().get(1).read();
		assertEquals(0, arch.getExtbus1().get());   // registrador 1
		assertEquals(1, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubRegRegPositivo() {
		// 9 (reg0) - 4 (reg1) = 5: a ordem e regA - regB, e nao o contrario
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 1;
		arch.getExtbus1().put(9);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(4);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.subRegReg();
		arch.getRegistersList().get(1).read();
		assertEquals(5, arch.getExtbus1().get());   // registrador 1
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubMemReg() {
		// 20 (mem[40]) - 5 (reg0) = 15 em reg0; a memoria nao muda
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 40;
		arch.getMemory().getDataList()[12] = 0;
		arch.getMemory().getDataList()[40] = 20;   // memoria[40]
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subMemReg();
		arch.getRegistersList().get(0).read();
		assertEquals(15, arch.getExtbus1().get());   // registrador 0
		assertEquals(20, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubMemRegNegativo() {
		// 5 (mem[40]) - 8 (reg0) = -3; flag negativo ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 40;
		arch.getMemory().getDataList()[12] = 0;
		arch.getMemory().getDataList()[40] = 5;   // memoria[40]
		arch.getExtbus1().put(8);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subMemReg();
		arch.getRegistersList().get(0).read();
		assertEquals(-3, arch.getExtbus1().get());   // registrador 0
		assertEquals(5, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubMemRegZero() {
		// 7 (mem[40]) - 7 (reg0) = 0; flag zero ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 40;
		arch.getMemory().getDataList()[12] = 0;
		arch.getMemory().getDataList()[40] = 7;   // memoria[40]
		arch.getExtbus1().put(7);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subMemReg();
		arch.getRegistersList().get(0).read();
		assertEquals(0, arch.getExtbus1().get());   // registrador 0
		assertEquals(7, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(1, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubRegMem() {
		// 5 (reg0) - 9 (mem[40]) = -4 gravado em mem[40]; reg0 e mem[41] nao mudam
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 40;
		arch.getMemory().getDataList()[40] = 9;   // memoria[40]
		arch.getMemory().getDataList()[41] = 77;   // memoria[41]
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subRegMem();
		arch.getRegistersList().get(0).read();
		assertEquals(5, arch.getExtbus1().get());   // registrador 0
		assertEquals(-4, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(77, arch.getMemory().getDataList()[41]);   // memoria[41]
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubRegMemZero() {
		// 6 (reg0) - 6 (mem[40]) = 0 em mem[40]; flag zero ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 40;
		arch.getMemory().getDataList()[40] = 6;   // memoria[40]
		arch.getExtbus1().put(6);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subRegMem();
		arch.getRegistersList().get(0).read();
		assertEquals(6, arch.getExtbus1().get());   // registrador 0
		assertEquals(0, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(1, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubRegMemPositivo() {
		// 10 (reg0) - 3 (mem[40]) = 7 em mem[40]
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 40;
		arch.getMemory().getDataList()[40] = 3;   // memoria[40]
		arch.getExtbus1().put(10);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subRegMem();
		arch.getRegistersList().get(0).read();
		assertEquals(10, arch.getExtbus1().get());   // registrador 0
		assertEquals(7, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubRegMemNaoDeixaEscritaPendente() {
		// depois do microcodigo, uma gravacao normal na memoria deve funcionar
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getMemory().getDataList()[12] = 40;
		arch.getMemory().getDataList()[40] = 9;   // memoria[40]
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subRegMem();
		// uma gravacao normal na memoria (endereco e depois dado) nao pode ficar pendente
		arch.getExtbus1().put(41);
		arch.getMemory().store();
		arch.getExtbus1().put(123);
		arch.getMemory().store();
		arch.getRegistersList().get(0).read();
		assertEquals(5, arch.getExtbus1().get());   // registrador 0
		assertEquals(-4, arch.getMemory().getDataList()[40]);   // memoria[40]
		assertEquals(123, arch.getMemory().getDataList()[41]);   // memoria[41]
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubImmReg() {
		// 20 (imediato) - 5 (reg0) = 15 em reg0
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 20;
		arch.getMemory().getDataList()[12] = 0;
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subImmReg();
		arch.getRegistersList().get(0).read();
		assertEquals(15, arch.getExtbus1().get());   // registrador 0
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubImmRegNegativo() {
		// 3 (imediato) - 8 (reg0) = -5; flag negativo ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 3;
		arch.getMemory().getDataList()[12] = 0;
		arch.getExtbus1().put(8);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subImmReg();
		arch.getRegistersList().get(0).read();
		assertEquals(-5, arch.getExtbus1().get());   // registrador 0
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubImmRegZero() {
		// 4 (imediato) - 4 (reg0) = 0; flag zero ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 4;
		arch.getMemory().getDataList()[12] = 0;
		arch.getExtbus1().put(4);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subImmReg();
		arch.getRegistersList().get(0).read();
		assertEquals(0, arch.getExtbus1().get());   // registrador 0
		assertEquals(1, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testSubImmRegImediatoNegativo() {
		// -2 (imediato) - 5 (reg0) = -7
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = -2;
		arch.getMemory().getDataList()[12] = 0;
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.subImmReg();
		arch.getRegistersList().get(0).read();
		assertEquals(-7, arch.getExtbus1().get());   // registrador 0
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testIncReg() {
		// 5 (reg0) + 1 = 6; reg1 nao muda; PC avanca so um parametro
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getExtbus1().put(5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(50);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.incReg();
		arch.getRegistersList().get(0).read();
		assertEquals(6, arch.getExtbus1().get());   // registrador 0
		arch.getRegistersList().get(1).read();
		assertEquals(50, arch.getExtbus1().get());   // registrador 1
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(12, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testIncRegZero() {
		// -1 (reg0) + 1 = 0; flag zero ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getExtbus1().put(-1);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.incReg();
		arch.getRegistersList().get(0).read();
		assertEquals(0, arch.getExtbus1().get());   // registrador 0
		assertEquals(1, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(12, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testIncRegNegativo() {
		// -5 (reg0) + 1 = -4; flag negativo ligada
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 0;
		arch.getExtbus1().put(-5);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.incReg();
		arch.getRegistersList().get(0).read();
		assertEquals(-4, arch.getExtbus1().get());   // registrador 0
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(1, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(12, arch.getExtbus1().get());   // PC na proxima instrucao
	}

	@Test
	public void testIncRegOutroRegistrador() {
		// inc %reg1: reg0 nao pode ser alterado
		Architecture arch = new Architecture();
		// PC aponta para a posicao 10
		arch.getExtbus1().put(10);
		arch.getPC().store();
		// parametros da instrucao, a partir da posicao 11
		arch.getMemory().getDataList()[11] = 1;
		arch.getExtbus1().put(100);
		arch.getRegistersList().get(0).store();   // registrador 0
		arch.getExtbus1().put(7);
		arch.getRegistersList().get(1).store();   // registrador 1
		arch.incReg();
		arch.getRegistersList().get(1).read();
		assertEquals(8, arch.getExtbus1().get());   // registrador 1
		arch.getRegistersList().get(0).read();
		assertEquals(100, arch.getExtbus1().get());   // registrador 0
		assertEquals(0, arch.getFlags().getBit(0));   // zero
		assertEquals(0, arch.getFlags().getBit(1));   // negativo
		arch.getPC().read();
		assertEquals(12, arch.getExtbus1().get());   // PC na proxima instrucao
	}
	
	@Test
	public void testSub() {
		Architecture arch = new Architecture();
		
		/*************************
		 * first test: 5 (rpg) - 8 (mem-40) = -3 (rpg)
		 ***********************************************/
		
		//storing the number 8 i the memory, in position 40
		arch.getExtbus1().put(40);
		arch.getMemory().store();
		arch.getExtbus1().put(8);
		arch.getMemory().store();
		//storing the number 5 in the external bus
		arch.getExtbus1().put(5);
		//moving this number 5 into the rpg
		arch.getREG0().store();
		
		//moreover, the number 40 must be in the position next to PC. (to perform sub 40)
		//in this test, PC will point to 10 and the 40 will be in the position 11
		arch.getExtbus1().put(11);
		arch.getMemory().store();
		arch.getExtbus1().put(40); //40 is in position 11
		arch.getMemory().store();
		arch.getExtbus1().put(10);
		arch.getPC().store();      //PC points to position 10
		
		//now we can perform the sub method. 
		//we will sub, from the number 5 (stored in the rpg) 
		//the number 8 (stored in the memory, position 40)
		//result must be into rpg
		arch.sub();
		arch.getREG0().read();
		//the bus must contains the number -3
		assertEquals(-3, arch.getExtbus1().get());
		
		//flags bits must be 0 (bit zero) and 1 (bit negative)
		assertEquals(0, arch.getFlags().getBit(0));
		assertEquals(1, arch.getFlags().getBit(1));
		
		
		//PC must be pointing to 12
		arch.getPC().read();
		assertEquals(12, arch.getExtbus1().get());

		/*************************
		 * second test: 5 (rpg) - 5 (mem-50) = 0 (rpg)
		 ***********************************************/
		
		//storing the number 5 in the memory, in position 50
		arch.getExtbus1().put(50);
		arch.getMemory().store();
		arch.getExtbus1().put(5);
		arch.getMemory().store();
		//storing the number 5 in the external bus
		arch.getExtbus1().put(5);
		//moving this number 5 into the rpg
		arch.getREG0().store();
		
		//moreover, the number 50 must be in the position next to PC. (to perform sub 50)
		//in this test, PC will point to 12 and the 50 will be in the position 13
		arch.getExtbus1().put(13);
		arch.getMemory().store();
		arch.getExtbus1().put(50); //50 is in position 13
		arch.getMemory().store();
		arch.getExtbus1().put(12);
		arch.getPC().store();      //PC points to position 12
		
		
		//now we can perform the sub method. 
		//we will sub, from the number 5 (stored in the rpg) 
		//the number 5 (already stored in the memory, position 50)
		//result must be into rpg
		arch.sub();
		arch.getREG0().read();
		//the bus must contains the number 0
		assertEquals(0, arch.getExtbus1().get());
		
		//flags bits must be 1 (bit zero) and 0 (bit negative)
		assertEquals(1, arch.getFlags().getBit(0));
		assertEquals(0, arch.getFlags().getBit(1));
		
		//PC must be pointing to 14
		arch.getPC().read();
		assertEquals(14, arch.getExtbus1().get());
		
		/*************************
		 * third test: 5 (rpg) - 3 (mem-60) = 2 (rpg)
		 ***********************************************/
		
		//storing the number 3 in the memory, in position 60
		arch.getExtbus1().put(60);
		arch.getMemory().store();
		arch.getExtbus1().put(3);
		arch.getMemory().store();
		//storing the number 5 in the external bus
		arch.getExtbus1().put(5);
		//moving this number 5 into the rpg
		arch.getREG0().store();
		
		//moreover, the number 60 must be in the position next to PC. (to perform sub 60)
		//in this test, PC will point to 14 and the 60 will be in the position 15
		arch.getExtbus1().put(15);
		arch.getMemory().store();
		arch.getExtbus1().put(60); //60 is in position 15
		arch.getMemory().store();
		arch.getExtbus1().put(14);
		arch.getPC().store();      //PC points to position 14
		
		
		//now we can perform the sub method. 
		//we will sub, from the number 5 (stored in the rpg) 
		//the number 3 (already stored in the memory, position 60)
		//result must be into rpg
		arch.sub();
		arch.getREG0().read();
		//the bus must contains the number 2
		assertEquals(2, arch.getExtbus1().get());
		
		//flags bits must be 0 (bit zero) and 0 (bit negative)
		assertEquals(0, arch.getFlags().getBit(0));
		assertEquals(0, arch.getFlags().getBit(1));
		
		//PC must be pointing to 16
		arch.getPC().read();
		assertEquals(16, arch.getExtbus1().get());
	}
	
	@Test
	public void testJmp() {
		Architecture arch = new Architecture();
		//storing the number 10 in PC
		arch.getIntbus2().put(10);
		arch.getPC().internalStore();

		//storing the number 25 in the memory, in the position just before that one adressed by PC
		arch.getExtbus1().put(11); //the position is 11, once PC points to 10
		arch.getMemory().store();
		arch.getExtbus1().put(25);
		arch.getMemory().store();
		
		
		//testing if PC stores the number 10
		arch.getPC().read();
		assertEquals(10, arch.getExtbus1().get());
		
		//now we can perform the jmp method. 
		//we will move the the number 25 (stored in the 31th position in the memory) 
		//into the PC
		arch.jmp();
		arch.getPC().internalRead();;
		//the internalbus2 must contains the number 25
		assertEquals(25, arch.getIntbus2().get());

	}
	
	@Test
	public void testJz() {
		Architecture arch = new Architecture();
		
		//storing the number 30 in PC
		arch.getIntbus2().put(30);
		arch.getPC().internalStore();
		
		//storing the number 25 in the into the memory, in position 31, the position just after PC
		arch.getExtbus1().put(31);
		arch.getMemory().store();
		arch.getExtbus1().put(25);
		arch.getMemory().store();

		//now we can perform the jz method. 

		//CASE 1.
		//Bit ZERO is equals to 1
		arch.getFlags().setBit(0, 1);
		
		//So, we will move the the number 25 (stored in the 31th position in the memory) 
		//into the PC

		//testing if PC stores the number 30
		arch.getPC().read();
		assertEquals(30, arch.getExtbus1().get());		

		arch.jz();
		
		//PC must be storing the number 25
		arch.getPC().internalRead();
		assertEquals(25, arch.getIntbus2().get());
		
		//CASE 2.
		//Bit ZERO is equals to 0
		arch.getFlags().setBit(0, 0);
		//PC must have the number 30 initially (in this time, by using the external bus)
		arch.getExtbus1().put(30);
		arch.getPC().store();
		//destroying the data in external bus
		arch.getExtbus1().put(0);

		//testing if PC stores the number 30
		arch.getPC().read();
		assertEquals(30, arch.getExtbus1().get());	
		
		//Note that the memory was not changed. So, in position 31 we have the number 25
		
		//Once the ZERO bit is 0, we WILL NOT move the number 25 (stored in the 31th position in the memory)
		//into the PC.
		//The original PC position was 30. The parameter is in position 31. So, now PC must be pointing to 32
		arch.jz();
		//PC contains the number 32
		arch.getPC().internalRead();
		assertEquals(32, arch.getIntbus2().get());
	}
	
	@Test
	public void testJn() {
		Architecture arch = new Architecture();
		
		//storing the number 30 in PC
		arch.getIntbus2().put(30);
		arch.getPC().internalStore();
		
		//storing the number 25 in the into the memory, in position 31, the position just after PC
		arch.getExtbus1().put(31);
		arch.getMemory().store();
		arch.getExtbus1().put(25);
		arch.getMemory().store();

		//now we can perform the jn method.

		//CASE 1.
		//Bit NEGATIVE is equals to 1
		arch.getFlags().setBit(1, 1);
		
		//So, we will move the the number 25 (stored in the 31th position in the memory) 
		//into the PC

		//testing if PC stores the number 30
		arch.getPC().read();
		assertEquals(30, arch.getExtbus1().get());		

		arch.jn();
		
		//PC must be storng the number 25
		arch.getPC().internalRead();
		assertEquals(25, arch.getIntbus2().get());
		
		//CASE 2.
		//Bit NEGATIVE is equals to 0
		arch.getFlags().setBit(1, 0);
		//PC must have the number 30 initially (in this time, by using the external bus)
		arch.getExtbus1().put(30);
		arch.getPC().store();
		//destroying the data in external bus
		arch.getExtbus1().put(0);

		//testing if PC stores the number 30
		arch.getPC().read();
		assertEquals(30, arch.getExtbus1().get());	
		
		//Note that the memory was not changed. So, in position 31 we have the number 25
		
		//Once the ZERO bit is 0, we WILL NOT move the number 25 (stored in the 31th position in the memory)
		//into the PC.
		//The original PC position was 30. The parameter is in position 31. So, now PC must be pointing to 32
		arch.jn();
		//PC contains the number 32
		arch.getPC().internalRead();
		assertEquals(32, arch.getIntbus2().get());
	}
	
	@Test
	public void testRead() {
		Architecture arch = new Architecture();
		//storing the number 10 in RPG
		arch.getIntbus1().put(10);
		arch.getREG0().internalStore();
		//testing if RPG stores the number 10
		arch.getREG0().read();
		assertEquals(10, arch.getExtbus1().get());
		
		//storing the number 25 in the memory, in position 31
		arch.getExtbus1().put(31);
		arch.getMemory().store();
		arch.getExtbus1().put(25);
		arch.getMemory().store();
		
		//storing the number -100 in the memory, in position 25
		arch.getExtbus1().put(25);
		arch.getMemory().store();
		arch.getExtbus1().put(-100);
		arch.getMemory().store();
		
		//PC must be pointing to the address just before the parameter (where is the instruction)
		arch.getExtbus1().put(30);
		arch.getPC().store();

		//now we can perform the read method. 
		//scenery PC=30, mem[31]=25, mem[25]=-100 RPG=10
		//we will move the the number 25 (stored in the 31th position in the memory) 
		//into the RPG by using the move command (move 31)

		arch.read();
		arch.getREG0().internalRead();
		//the internalbus1 must contain the number -100 (that is stored in position 25)
		assertEquals(-100, arch.getREG0().getData());
		
		//PC must be pointing two positions after its original value
		arch.getPC().read();
		assertEquals(32, arch.getExtbus1().get());

	}
	
	@Test
	public void testStore() {
		Architecture arch = new Architecture();

		//storing the number 25 in the memory, in position 31
		arch.getMemory().getDataList()[31]=25;
		

		//now we can perform the store method. 
		//store X stores, in the position X, the data that is currently in RPG
		
		//let's put PC pointing to the position 11
		arch.getExtbus1().put(11);
		arch.getPC().store();
		//now lets put the parameter (the position where the data will be stored) into the position next to PC
		arch.getMemory().getDataList()[12]=31;
		
		//storing the number 155 in RPG
		arch.getIntbus1().put(155);
		arch.getREG0().internalStore();
		
		//testing if memory contains the number 25 in the 31th position
		arch.getExtbus1().put(31);
		arch.getMemory().read();
		assertEquals(25, arch.getExtbus1().get());
		
		//So, PC is pointing to memory[11], memory[12] has 31, memory [31] has 25 and RPG has 155
		
		//destroying data in externalbus 1
		arch.getExtbus1().put(0);

		arch.store();

		//now, memory[31] must be updated from 25 to 155
		assertEquals(155, arch.getMemory().getDataList()[31]);
		
		//PC must be pointing two positions after its original value
		arch.getPC().read();
		assertEquals(13, arch.getExtbus1().get());


	}
	
	@Test
	public void testLdi() {
		Architecture arch = new Architecture();
		//storing the number 10 in RPG
		arch.getIntbus1().put(10);
		arch.getREG0().internalStore();
		
		//the scenery: PC points to 50, mem[51] (parameter) is -40
		
		arch.getExtbus1().put(51);
		arch.getMemory().store();
		arch.getExtbus1().put(-40);
		arch.getMemory().store();
		
		arch.getExtbus1().put(50);
		arch.getPC().store();
		
		//destroying data in internalbus 1
		arch.getIntbus1().put(0);

		//now we can perform the ldi method. 
		//we will move the the number -40 (immediate value) 
		//into the rpg
		arch.ldi();
		
		arch.getREG0().read();
		//the externalbus1 must contains the number 44
		assertEquals(-40, arch.getExtbus1().get());
		
		//PC must be pointing two positions after its original value
		arch.getPC().read();
		assertEquals(52, arch.getExtbus1().get());

	}

	@Test
	public void testIRConnection() {
		Architecture arch = new Architecture();

		arch.getExtbus1().put(7);
		arch.getIR().store();

		assertEquals(7, arch.getIR().getData());

		arch.getExtbus1().put(0);
		arch.getIR().read();

		assertEquals(7, arch.getExtbus1().get());
	}
	
	@Test
	public void testInc() {
		Architecture arch = new Architecture();
		//storing the number 10 in RPG
		arch.getExtbus1().put(10);
		arch.getREG0().store();
		//testing if RPG stores the number 10
		arch.getREG0().read();
		assertEquals(10, arch.getExtbus1().get());

		//destroying data in externalbus 1
		arch.getExtbus1().put(0);
		
		//pc points to 50 (where we suppose the instruction is
		arch.getExtbus1().put(50);
		arch.getPC().store();

		//now we can perform the inc method. 
		arch.inc();
		arch.getREG0().read();
		//the externalbus1 must contains the number 11
		assertEquals(11, arch.getExtbus1().get());
		
		//PC must be pointing ONE position after its original value, because this command has no parameters!
		arch.getPC().read();
		assertEquals(51, arch.getExtbus1().get());

	}
	@Test
	public void testREGConnections() {
		Architecture arch = new Architecture();

		for (int i = 0; i < 4; i++) {

			// External bus to register
			arch.getExtbus1().put(42 + i);
			arch.getRegistersList().get(i).store();

			// Register to internal bus
			arch.getIntbus1().put(0);
			arch.getRegistersList().get(i).internalRead();

			assertEquals(42 + i, arch.getIntbus1().get());

			// Internal bus to register
			arch.getIntbus1().put(50 + i);
			arch.getRegistersList().get(i).internalStore();

			// Register to external bus
			arch.getExtbus1().put(0);
			arch.getRegistersList().get(i).read();

			assertEquals(50 + i, arch.getExtbus1().get());
		}
	}

	@Test
	public void testMoveRegReg() {
		Architecture arch = new Architecture();

		//storing the number 1 in the memory, in position 31
		arch.getMemory().getDataList()[31]=1;
		//storing the number 0 in the memory, in position 32
		arch.getMemory().getDataList()[32]=0;
		//making PC points to position 30
		arch.getExtbus1().put(30);
		arch.getPC().store();
		
		
		//now setting the registers values
		arch.getExtbus1().put(45);
		arch.getRegistersList().get(0).store(); //RPG0 has 45
		arch.getExtbus1().put(99);
		arch.getRegistersList().get(1).store(); //RPG1 has 99
		
		//executing the command move REG1 REG0.
		arch.moveRegReg();
		
		//testing if both REG1 and REG0 store the same value: 99
		arch.getRegistersList().get(0).read();
		assertEquals(99, arch.getExtbus1().get());
		arch.getRegistersList().get(1).read();
		assertEquals(99, arch.getExtbus1().get());
		
		//Testing if PC points to 3 positions after the original
		//PC was pointing to 30; now it must be pointing to 33
		arch.getPC().read();assertEquals(33, arch.getExtbus1().get());
	}
		
	
	@Test
	public void testFillCommandsList() {
		
		//all the instructions must be in Commands List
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
				move %reg0 %reg1 (reg1 <- Reg0)
		 */

		
		
		Architecture arch = new Architecture();
		ArrayList<String> commands = arch.getCommandsList();
		assertTrue("add".equals(commands.get(0)));
		assertTrue("sub".equals(commands.get(1)));
		assertTrue("jmp".equals(commands.get(2)));
		assertTrue("jz".equals(commands.get(3)));
		assertTrue("jn".equals(commands.get(4)));
		assertTrue("read".equals(commands.get(5)));
		assertTrue("store".equals(commands.get(6)));
		assertTrue("ldi".equals(commands.get(7)));
		assertTrue("inc".equals(commands.get(8)));
		assertTrue("moveRegReg".equals(commands.get(9)));
	}
	
	@Test
	public void testArchitectureComponents() {
		Architecture arch = new Architecture();
		ArrayList<components.Register> regs = arch.getRegistersList();
		assertEquals(9, regs.size());
		assertEquals("REG0", regs.get(0).getRegisterName());
		assertEquals("REG1", regs.get(1).getRegisterName());
		assertEquals("REG2", regs.get(2).getRegisterName());
		assertEquals("REG3", regs.get(3).getRegisterName());
		assertEquals("PC", regs.get(4).getRegisterName());
		assertEquals("IR", regs.get(5).getRegisterName());
		assertEquals("StkTOP", regs.get(6).getRegisterName());
		assertEquals("StkBOT", regs.get(7).getRegisterName());
		assertEquals("Flags", regs.get(8).getRegisterName());

		// StkTOP and StkBOT are connected to intbus2
		arch.getIntbus2().put(42);
		arch.getStkTOP().internalStore();
		arch.getIntbus2().put(0);
		arch.getStkTOP().internalRead();
		assertEquals(42, arch.getIntbus2().get());

		arch.getIntbus2().put(84);
		arch.getStkBOT().internalStore();
		arch.getIntbus2().put(0);
		arch.getStkBOT().internalRead();
		assertEquals(84, arch.getIntbus2().get());
	}

	@Test
	public void testReadExec() throws IOException {
		Architecture arch = new Architecture();
		arch.readExec("testFile");
		assertEquals(5, arch.getMemory().getDataList()[0]);
		assertEquals(4, arch.getMemory().getDataList()[1]);
		assertEquals(3, arch.getMemory().getDataList()[2]);
		assertEquals(2, arch.getMemory().getDataList()[3]);
		assertEquals(1, arch.getMemory().getDataList()[4]);
		assertEquals(0, arch.getMemory().getDataList()[5]);
		//testFile has no stack line: the stack keeps the default values
		assertEquals(127, arch.getStkBOT().getData());
		assertEquals(127, arch.getStkTOP().getData());
	}

	/* =====================================================================
	 *                    TESTES DE DESVIOS E PILHA
	 * ===================================================================== */

	/**
	 * Coloca um valor em PC (pelo barramento externo)
	 */
	private void setPC(Architecture arch, int value) {
		arch.getExtbus1().put(value);
		arch.getPC().store();
	}

	/**
	 * Coloca um valor num registrador de propósito geral (pelo barramento externo)
	 */
	private void setReg(Architecture arch, int regId, int value) {
		arch.getExtbus1().put(value);
		arch.getRegistersList().get(regId).store();
	}

	@Test
	public void testFillCommandsListDesviosPilha() {
		Architecture arch = new Architecture();
		ArrayList<String> commands = arch.getCommandsList();
		assertEquals("jnz", commands.get(20));
		assertEquals("jeq", commands.get(21));
		assertEquals("jgt", commands.get(22));
		assertEquals("call", commands.get(23));
		assertEquals("ret", commands.get(24));
	}

	@Test
	public void testPilhaInicial() {
		//sem programa carregado, a pilha está vazia no fim da memória
		Architecture arch = new Architecture();
		assertEquals(127, arch.getStkBOT().getData());
		assertEquals(127, arch.getStkTOP().getData());
		//initStack coloca StkTOP e StkBOT no mesmo endereço
		arch.initStack(120);
		assertEquals(120, arch.getStkBOT().getData());
		assertEquals(120, arch.getStkTOP().getData());
	}

	@Test
	public void testJnz() {
		Architecture arch = new Architecture();
		//cenário: PC=30, mem[31]=25 (alvo)
		arch.getMemory().getDataList()[31] = 25;

		//CASO 1: última operação deu zero (bit ZERO=1) -> desvia
		setPC(arch, 30);
		arch.getFlags().setBit(0, 1);
		arch.jnz();
		assertEquals(25, arch.getPC().getData());

		//CASO 2: última operação não deu zero (bit ZERO=0) -> segue para 32
		setPC(arch, 30);
		arch.getFlags().setBit(0, 0);
		arch.jnz();
		assertEquals(32, arch.getPC().getData());

		//CASO 3: o bit NEGATIVO não interfere
		setPC(arch, 30);
		arch.getFlags().setBit(0, 0);
		arch.getFlags().setBit(1, 1);
		arch.jnz();
		assertEquals(32, arch.getPC().getData());
	}

	@Test
	public void testJeqIguais() {
		Architecture arch = new Architecture();
		//jeq %REG1 %REG2 40 na posição 10
		arch.getMemory().getDataList()[11] = 1;
		arch.getMemory().getDataList()[12] = 2;
		arch.getMemory().getDataList()[13] = 40;
		setPC(arch, 10);
		setReg(arch, 1, 7);
		setReg(arch, 2, 7);
		arch.jeq();
		assertEquals(40, arch.getPC().getData());      //desviou
		assertEquals(7, arch.getREG1().getData());     //registradores não mudam
		assertEquals(7, arch.getREG2().getData());
		assertEquals(1, arch.getFlags().getBit(0));    //7 - 7 = 0
		assertEquals(0, arch.getFlags().getBit(1));
	}

	@Test
	public void testJeqDiferentes() {
		Architecture arch = new Architecture();
		arch.getMemory().getDataList()[11] = 1;
		arch.getMemory().getDataList()[12] = 2;
		arch.getMemory().getDataList()[13] = 40;
		setPC(arch, 10);
		setReg(arch, 1, 3);
		setReg(arch, 2, 9);
		arch.getFlags().setBit(0, 1); //flag ZERO "suja" de uma operação anterior
		arch.jeq();
		assertEquals(14, arch.getPC().getData());      //não desviou: próxima instrução
		assertEquals(3, arch.getREG1().getData());
		assertEquals(9, arch.getREG2().getData());
		assertEquals(0, arch.getFlags().getBit(0));    //3 - 9 = -6
		assertEquals(1, arch.getFlags().getBit(1));
	}

	@Test
	public void testJeqMesmoRegistrador() {
		Architecture arch = new Architecture();
		//jeq %REG3 %REG3 40: sempre desvia
		arch.getMemory().getDataList()[11] = 3;
		arch.getMemory().getDataList()[12] = 3;
		arch.getMemory().getDataList()[13] = 40;
		setPC(arch, 10);
		setReg(arch, 3, -5);
		arch.jeq();
		assertEquals(40, arch.getPC().getData());
		assertEquals(-5, arch.getREG3().getData());
	}

	@Test
	public void testJgtMaior() {
		Architecture arch = new Architecture();
		//jgt %REG0 %REG1 60 na posição 20
		arch.getMemory().getDataList()[21] = 0;
		arch.getMemory().getDataList()[22] = 1;
		arch.getMemory().getDataList()[23] = 60;
		setPC(arch, 20);
		setReg(arch, 0, 10);
		setReg(arch, 1, 4);
		arch.jgt();
		assertEquals(60, arch.getPC().getData());      //10 > 4: desviou
		assertEquals(10, arch.getREG0().getData());    //registradores não mudam
		assertEquals(4, arch.getREG1().getData());
	}

	@Test
	public void testJgtIgual() {
		Architecture arch = new Architecture();
		arch.getMemory().getDataList()[21] = 0;
		arch.getMemory().getDataList()[22] = 1;
		arch.getMemory().getDataList()[23] = 60;
		setPC(arch, 20);
		setReg(arch, 0, 4);
		setReg(arch, 1, 4);
		arch.jgt();
		assertEquals(24, arch.getPC().getData());      //4 > 4 é falso: próxima instrução
	}

	@Test
	public void testJgtMenor() {
		Architecture arch = new Architecture();
		arch.getMemory().getDataList()[21] = 0;
		arch.getMemory().getDataList()[22] = 1;
		arch.getMemory().getDataList()[23] = 60;
		setPC(arch, 20);
		setReg(arch, 0, 2);
		setReg(arch, 1, 4);
		arch.getFlags().setBit(1, 1); //flag NEGATIVO "suja" de uma operação anterior
		arch.jgt();
		assertEquals(24, arch.getPC().getData());      //2 > 4 é falso
		assertEquals(2, arch.getREG0().getData());
		assertEquals(4, arch.getREG1().getData());
	}

	@Test
	public void testJgtNegativos() {
		Architecture arch = new Architecture();
		//jgt %REG2 %REG3 60: -1 > -8
		arch.getMemory().getDataList()[21] = 2;
		arch.getMemory().getDataList()[22] = 3;
		arch.getMemory().getDataList()[23] = 60;
		setPC(arch, 20);
		setReg(arch, 2, -1);
		setReg(arch, 3, -8);
		arch.jgt();
		assertEquals(60, arch.getPC().getData());
	}

	@Test
	public void testCall() {
		Architecture arch = new Architecture();
		arch.initStack(120);
		//call 50 na posição 10: o endereço de retorno é 12
		arch.getMemory().getDataList()[11] = 50;
		setPC(arch, 10);
		setReg(arch, 0, 33);
		arch.getFlags().setBit(1, 1);
		arch.call();
		assertEquals(50, arch.getPC().getData());                 //desviou para a sub-rotina
		assertEquals(12, arch.getMemory().getDataList()[120]);    //push do retorno em StkTOP
		assertEquals(119, arch.getStkTOP().getData());            //StkTOP recuou uma posição
		assertEquals(120, arch.getStkBOT().getData());            //StkBOT não muda
		assertEquals(33, arch.getREG0().getData());               //registradores não mudam
		assertEquals(1, arch.getFlags().getBit(1));               //flags não mudam
		assertEquals(0, arch.getFlags().getBit(0));
	}

	@Test
	public void testRet() {
		Architecture arch = new Architecture();
		arch.initStack(120);
		//pilha com um elemento: mem[120]=12, StkTOP=119
		arch.getMemory().getDataList()[120] = 12;
		arch.getIntbus2().put(119);
		arch.getStkTOP().internalStore();
		setPC(arch, 55);
		arch.ret();
		assertEquals(12, arch.getPC().getData());      //voltou para o endereço de retorno
		assertEquals(120, arch.getStkTOP().getData()); //StkTOP avançou: pilha vazia de novo
		assertEquals(120, arch.getStkBOT().getData());
	}

	@Test
	public void testRetPilhaVazia() {
		Architecture arch = new Architecture();
		arch.initStack(120);
		arch.getMemory().getDataList()[120] = 99;   //lixo na posição do fundo
		arch.getMemory().getDataList()[121] = 77;   //lixo (variável) acima do fundo
		setPC(arch, 55);
		arch.ret();
		assertEquals(56, arch.getPC().getData());      //nada a desempilhar: segue em frente
		assertEquals(120, arch.getStkTOP().getData()); //StkTOP não passa de StkBOT
		assertEquals(120, arch.getStkBOT().getData());
		assertEquals(1, arch.getFlags().getBit(0));    //ZERO indica pilha vazia
	}

	@Test
	public void testCallRetIdaEVolta() {
		Architecture arch = new Architecture();
		arch.initStack(125);
		//call 40 em 0; ret em 40
		arch.getMemory().getDataList()[0] = 23;
		arch.getMemory().getDataList()[1] = 40;
		arch.getMemory().getDataList()[40] = 24;
		setPC(arch, 0);
		arch.call();
		assertEquals(40, arch.getPC().getData());
		assertEquals(124, arch.getStkTOP().getData());
		arch.ret();
		assertEquals(2, arch.getPC().getData());       //instrução seguinte ao call
		assertEquals(125, arch.getStkTOP().getData());
	}

	@Test
	public void testCallRetAninhadosExecutando() {
		//programa executado pela unidade de controle (fetch/decode/execute):
		// 0: call 10        ; 23 10
		// 2: inc %REG0      ; 19 0
		// 4: -1 (fim)
		//10: inc %REG1      ; 19 1     <- sub-rotina A
		//12: call 20        ; 23 20
		//14: inc %REG1      ; 19 1
		//16: ret            ; 24
		//20: inc %REG2      ; 19 2     <- sub-rotina B
		//22: ret            ; 24
		Architecture arch = new Architecture();
		arch.initStack(125);
		int prog[] = new int[30];
		prog[0]=23; prog[1]=10; prog[2]=19; prog[3]=0; prog[4]=-1;
		prog[10]=19; prog[11]=1; prog[12]=23; prog[13]=20; prog[14]=19; prog[15]=1; prog[16]=24;
		prog[20]=19; prog[21]=2; prog[22]=24;
		for (int i = 0; i < prog.length; i++)
			arch.getMemory().getDataList()[i] = prog[i];
		arch.controlUnitEexec();
		assertEquals(1, arch.getREG0().getData());     //voltou para o programa principal
		assertEquals(2, arch.getREG1().getData());     //A executou antes e depois de chamar B
		assertEquals(1, arch.getREG2().getData());     //B executou uma vez
		assertEquals(125, arch.getStkTOP().getData()); //pilha vazia no final
		assertEquals(14, arch.getMemory().getDataList()[124]); //último push (retorno de B)
		assertEquals(4, arch.getPC().getData());       //parou no -1
	}

	@Test
	public void testReadExecComPilha() throws IOException {
		//o montador grava o fundo da pilha na linha depois do -1
		java.io.File f = java.io.File.createTempFile("pilha", ".dxf");
		f.deleteOnExit();
		java.io.FileWriter w = new java.io.FileWriter(f);
		w.write("12\n-1\n0\n24\n-1\n125");   //contém um -1 como parâmetro (move -1 %REG0)
		w.close();
		String name = f.getAbsolutePath();
		name = name.substring(0, name.length() - 4);
		Architecture arch = new Architecture();
		arch.readExec(name);
		assertEquals(125, arch.getStkBOT().getData());
		assertEquals(125, arch.getStkTOP().getData());
		assertEquals(12, arch.getMemory().getDataList()[0]);
		assertEquals(-1, arch.getMemory().getDataList()[1]);
		assertEquals(0, arch.getMemory().getDataList()[2]);
		assertEquals(24, arch.getMemory().getDataList()[3]);
		assertEquals(-1, arch.getMemory().getDataList()[4]);
		assertEquals(0, arch.getMemory().getDataList()[5]);  //o 125 não vai para a memória
	}

	@Test
	public void testMontaEExecutaDesviosPilha() throws IOException {
		//teste ponta a ponta: .dsf -> Assembler -> .dxf -> Architecture
		java.io.File f = java.io.File.createTempFile("prog", ".dsf");
		f.deleteOnExit();
		String name = f.getAbsolutePath();
		name = name.substring(0, name.length() - 4);
		new java.io.File(name + ".dxf").deleteOnExit();
		java.io.FileWriter w = new java.io.FileWriter(f);
		w.write("x\n"
				+ "move 3 %REG0\n"
				+ "move 0 %REG1\n"
				+ "laco:\n"
				+ "call soma\n"
				+ "jgt %REG0 %REG1 laco\n"
				+ "jeq %REG0 %REG1 fim\n"
				+ "move 99 %REG3\n"
				+ "fim:\n"
				+ "move %REG2 x\n"
				+ "soma:\n"
				+ "inc %REG1\n"
				+ "add %REG1 %REG2\n"
				+ "ret\n");
		w.close();
		assembler.Assembler ass = new assembler.Assembler();
		ass.read(name);
		ass.parse();
		ass.makeExecutable(name);
		Architecture arch = new Architecture();
		arch.readExec(name);
		assertEquals(126, arch.getStkBOT().getData()); //1 variável (127): pilha começa em 126
		arch.controlUnitEexec();
		//REG2 acumula 1 + 2 + 3 = 6 e é guardado em x;
		//depois o programa "cai" na sub-rotina e o ret com pilha vazia segue até o fim
		assertEquals(3, arch.getREG0().getData());
		assertEquals(4, arch.getREG1().getData());
		assertEquals(6, arch.getMemory().getDataList()[127]);
		assertEquals(0, arch.getREG3().getData());     //nunca executou o move 99
		assertEquals(126, arch.getStkTOP().getData()); //pilha vazia no final
	}

	@Test
	public void testProgramaExemploDesviosPilha() throws IOException {
		//monta e executa o programa de exemplo que está na raiz do projeto
		assembler.Assembler ass = new assembler.Assembler();
		ass.read("programa_desvios_pilha");
		ass.parse();
		ass.makeExecutable("programa_desvios_pilha");
		Architecture arch = new Architecture();
		arch.readExec("programa_desvios_pilha");
		//3 variáveis (a=127, b=126, res=125): a pilha começa em 124
		assertEquals(124, arch.getStkBOT().getData());
		assertEquals(124, arch.getStkTOP().getData());
		arch.controlUnitEexec();
		//mult calculou res = a*b = 12 com call aninhado (mult -> somaa);
		//depois: jeq, jnz, jn levaram ao bloco "negativo" (nenhum código de erro 97/98/99)
		assertEquals(4, arch.getMemory().getDataList()[127]);    //a
		assertEquals(3, arch.getMemory().getDataList()[126]);    //b
		assertEquals(-10, arch.getMemory().getDataList()[125]);  //res = 2 - 12
		assertEquals(12, arch.getREG0().getData());
		assertEquals(-10, arch.getREG1().getData());
		assertEquals(-7, arch.getREG2().getData());
		assertEquals(-14, arch.getREG3().getData());
		//pilha vazia de novo no final (o ret do programa principal não desempilhou nada)
		assertEquals(124, arch.getStkTOP().getData());
		assertEquals(124, arch.getStkBOT().getData());
	}

	@Test(timeout = 2000)
	public void testControlUnit() {
		Architecture arch = new Architecture(false);

		// Loading instructions into memory
		arch.getMemory().getDataList()[0] = 7;
		arch.getMemory().getDataList()[1] = 25;
		arch.getMemory().getDataList()[2] = -1;

		// Executing the program
		arch.controlUnitEexec();

		// Checking the registers
		assertEquals(25, arch.getREG0().getData());
		assertEquals(2, arch.getPC().getData());
		assertEquals(-1, arch.getIR().getData());
	}
}
