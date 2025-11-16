.text
.globl encrypt_data

extract_data:
    #a0 = str
    #a1 = token
    #a2 = unit
    #a3 = value

token_shearch:
    lb t0 , 0(a0)
    beqz t0 , not_found
    mv t1,a0
    mv t2,a1

com_loop:
    lb t3,0(t1)
    lb t4,0(t2)
    beqz t4, token_found
    bne t3,t4,next_char
    addi t1,t1,1
    addi t2,t2,1
    j com_loop

next_char:
    addi a0,a0,1
    j token_shearch


token_found:
    mv a0,1

find_unit:
    lb t0,0(a0)
    beqz t0,not_found




not_found:
    li a0,0
    ret