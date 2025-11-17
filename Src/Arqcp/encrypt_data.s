.section .text
.globl extract_data

extract_data:

    mv t0, a0             # t0 = current string position
    mv t1, a1             # t1 = token to search
    mv t2, a2             # t2 = unit output pointer
    mv t3, a3             # t3 = value output pointer


search_token:
    lb t4, 0(t0)          # load byte from string
    beqz t4, fail         # if end of string, fail
    mv t5, t0             # t5 = current string pos for comparison
    mv t6, t1             # t6 = token pointer

check_token:
    lb t7, 0(t5)          # load char from string
    lb t8, 0(t6)          # load char from token
    beqz t8, token_found   # end of token, match found
    beqz t7, next_char    # string ended, move to next
    bne t7, t8, next_char # chars differ, move to next
    addi t5, t5, 1        # advance string pointer
    addi t6, t6, 1        # advance token pointer
    j check_token

next_char:
    addi t0, t0, 1
    j search_token

token_found:
    mv t0, t5             # move to position after token


find_unit:
    lb t4, 0(t0)
    beqz t4, fail         # end of string, fail
    li t6, '&'
    bne t4, t6, next_unit_char
    addi t0, t0, 1
    li t6, 'u'
    lb t4, 0(t0)
    bne t4, t6, next_unit_char
    addi t0, t0, 1
    li t6, 'n'
    lb t4, 0(t0)
    bne t4, t6, next_unit_char
    addi t0, t0, 1
    li t6, 'i'
    lb t4, 0(t0)
    bne t4, t6, next_unit_char
    addi t0, t0, 1
    li t6, 't'
    lb t4, 0(t0)
    bne t4, t6, next_unit_char
    addi t0, t0, 1
    li t6, ':'
    lb t4, 0(t0)
    bne t4, t6, next_unit_char
    addi t0, t0, 1
    j copy_unit

next_unit_char:
    addi t0, t0, 1
    j find_unit

copy_unit:
    lb t4, 0(t0)
    beqz t4, fail         # end of string, fail
    li t6, '&'
    beq t4, t6, unit_done
    sb t4, 0(t2)          # store char to output
    addi t0, t0, 1
    addi t2, t2, 1
    j copy_unit

unit_done:
    sb zero, 0(t2)        # null terminate unit string


find_value:
    lb t4, 0(t0)
    beqz t4, fail
    li t6, '&'
    bne t4, t6, next_value_char
    addi t0, t0, 1
    li t6, 'v'
    lb t4, 0(t0)
    bne t4, t6, next_value_char
    addi t0, t0, 1
    li t6, 'a'
    lb t4, 0(t0)
    bne t4, t6, next_value_char
    addi t0, t0, 1
    li t6, 'l'
    lb t4, 0(t0)
    bne t4, t6, next_value_char
    addi t0, t0, 1
    li t6, 'u'
    lb t4, 0(t0)
    bne t4, t6, next_value_char
    addi t0, t0, 1
    li t6, 'e'
    lb t4, 0(t0)
    bne t4, t6, next_value_char
    addi t0, t0, 1
    li t6, ':'
    lb t4, 0(t0)
    bne t4, t6, next_value_char
    addi t0, t0, 1
    j parse_value

next_value_char:
    addi t0, t0, 1
    j find_value

parse_value:
    li t4, 0      # accumulato

atoi_loop:
    lb t5, 0(t0)
    beqz t5, value_done
    li t6, '0'
    blt t5, t6, value_done
    li t6, '9'
    bgt t5, t6, value_done
    addi t5, t5, -48      # convert char to int
    li t6, 10
    mul t4, t4, t6
    add t4, t4, t5
    addi t0, t0, 1
    j atoi_loop

value_done:
    sw t4, 0(t3)          # store integer to output
    li a0, 1              # return success
    ret

fail:
    sb zero, 0(a2)        # unit = ""
    sw zero, 0(a3)        # value = 0
    li a0, 0
    ret
