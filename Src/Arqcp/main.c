#include <stdio.h> 

#include "arqcp.h"

int main(void) {
  char out[100]; 
  int ok;
        
    ok = encrypt_data("HELLO", 3, out); printf("encrypt ok=%d out=%s\n", ok, out);
                
    ok = decrypt_data(out, 3, out); printf("decrypt ok=%d out=%s\n", ok, out);
                        
    ok = encrypt_data("TEST1", 4, out); printf("invalid char ok=%d out=%s\n", ok, out);
                                
     ok = encrypt_data("ABC", 0, out); printf("invalid key ok=%d  out=%s\n", ok, out);
                                        
 return 0;
}
                                                                                                                                                    
