#include <stdio.h>
#include "arqcp.h"

int main(void) {
    char out[100];
    int ok;

    printf("=== ENCRYPT / DECRYPT TESTS ===\n");

    ok = encrypt_data("HELLO", 3, out);
    printf("encrypt ok=%d out=%s\n", ok, out);

    ok = decrypt_data(out, 3, out);
    printf("decrypt ok=%d out=%s\n", ok, out);

    ok = encrypt_data("TEST1", 4, out);
    printf("invalid char ok=%d out=%s\n", ok, out);

    ok = encrypt_data("ABC", 0, out);
    printf("invalid key ok=%d out=%s\n", ok, out);

    printf("\n=== USAC03: extract_data TESTS ===\n");

    char str [] =" TEMP & unit : celsius & value :20# HUM & unit : percentage & value :80 ";
    char token [] =" TEMP " ;
    char unit [20];
    int value ;
    int res = extract_data ( str , token , unit , & value );
    printf ( "%d :%s ,% d \n" , res , unit , value );

    char token2 [] =" AAA " ;
    res = extract_data ( str , token2 , unit , & value );
    printf ( "%d :%s ,% d \n" , res , unit , value );


    printf("\n=== CIRCULAR BUFFER TESTS (USAC05 & USAC06) ===\n");

    int buffer[3];
    int length = 3;
    int nelem = 0;
    int head = 0;
    int tail = 0;
    int value;


    printf("\n-- USAC05: enqueue into empty buffer --\n");
    ok = enqueue_value(buffer, length, &nelem, &tail, &head, 10);
    printf("enqueue 10 -> ok=%d nelem=%d head=%d tail=%d\n",
           ok, nelem, head, tail);


    printf("\n-- USAC05: enqueue into partially full buffer --\n");
    ok = enqueue_value(buffer, length, &nelem, &tail, &head, 20);
    printf("enqueue 20 -> ok=%d nelem=%d head=%d tail=%d\n",
           ok, nelem, head, tail);


    printf("\n-- USAC05: enqueue that makes buffer full --\n");
    ok = enqueue_value(buffer, length, &nelem, &tail, &head, 30);
    printf("enqueue 30 (buffer becomes full) -> ok=%d nelem=%d head=%d tail=%d\n",
           ok, nelem, head, tail);


    printf("\n-- USAC05: enqueue when buffer is full (overwrite oldest) --\n");
    ok = enqueue_value(buffer, length, &nelem, &tail, &head, 40);
    printf("enqueue 40 (overwrite) -> ok=%d nelem=%d head=%d tail=%d\n",
           ok, nelem, head, tail);
    printf("buffer contents now: [%d, %d, %d]\n",
           buffer[0], buffer[1], buffer[2]);


    printf("\n-- USAC06: dequeue when buffer has elements --\n");
    ok = dequeue_value(buffer, length, &nelem, &tail, &head, &value);
    printf("dequeue -> ok=%d value=%d nelem=%d head=%d tail=%d\n",
           ok, value, nelem, head, tail);


    printf("\n-- USAC06: dequeue when buffer is empty --\n");
    while (nelem > 0) {
        dequeue_value(buffer, length, &nelem, &tail, &head, &value);
    }
    ok = dequeue_value(buffer, length, &nelem, &tail, &head, &value);
    printf("dequeue on empty buffer -> ok=%d nelem=%d head=%d tail=%d\n",
           ok, nelem, head, tail);

    return 0;
}
                                                                                                                                                  
