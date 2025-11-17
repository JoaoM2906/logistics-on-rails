#include <string.h>  
#include "../../unity.h"
#include "asm.h" 


void callfunc ( void (*f)(int *p, char x), int *p, char x );  

void setUp(void) {
    // set stuff up here
}

void tearDown(void) {
    // clean stuff up here
}



void run_test(int x, char bitpos, int expected )
{
    int  v[3]={0x55555555,0x55555555,0x55555555}; 

    v[1]=x;     

	callfunc(set_2bits,&v[1],bitpos);
    
    TEST_ASSERT_EQUAL_INT64(expected,v[1]); 
    TEST_ASSERT_EQUAL_INT64(0x55555555,v[0]); 
    TEST_ASSERT_EQUAL_INT64(0x55555555,v[2]); 
    
}


void test_Zero()
{ 
    run_test(0,0,0x80000001); 
}
void test_One()
{ 
    run_test(0x80000001,0,0x80000001); 
}
void test_Four()
{ 
    run_test(0x80000001,4,0x88000011); 
}
void test_Eight()
{ 
    run_test(0x80000001,12,0x80081001); 
}
void test_Twelve()
{ 
    run_test(0x80081001,12,0x80081001); 
}


int main()
  { 

    UNITY_BEGIN();
    RUN_TEST(test_Zero);
    RUN_TEST(test_One);
    RUN_TEST(test_Four);
    RUN_TEST(test_Eight);
    RUN_TEST(test_Twelve);
    return UNITY_END();  

  } 






