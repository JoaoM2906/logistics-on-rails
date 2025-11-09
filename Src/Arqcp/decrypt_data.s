.text
.globl decrypt_data

decrypt_data:
   addi    sp, sp, -16
   sw      ra, 12(sp)

   li      t0, 1
   blt     a1, t0, DEC_FAIL
   li      t0, 26
   bgt     a1, t0, DEC_FAIL

DEC_LOOP:
   lbu     t1, 0(a0)
   beqz    t1, DEC_FINISH_SUCCESS

   li      t2, 'A'
   blt     t1, t2, DEC_FAIL_CHAR
   li      t3, 'Z'
   bgt     t1, t3, DEC_FAIL_CHAR

   addi    t1, t1, -65
   sub     t1, t1, a1

DEC_NORM_NEG:
   bge     t1, zero, DEC_NORM_GE0
   addi    t1, t1, 26
   j       DEC_NORM_NEG

DEC_NORM_GE0:
   li      t4, 26
DEC_NORM_GE26:
   blt     t1, t4, DEC_NORM_DONE
   addi    t1, t1, -26
   j       DEC_NORM_GE26
DEC_NORM_DONE:

   addi    t1, t1, 65
   sb      t1, 0(a2)
   addi    a0, a0, 1
   addi    a2, a2, 1
   j       DEC_LOOP

DEC_FINISH_SUCCESS:
   sb      zero, 0(a2)
   li      a0, 1
   lw      ra, 12(sp)
   addi    sp, sp, 16
   ret

DEC_FAIL_CHAR:
DEC_FAIL:
   sb      zero, 0(a2)
   li      a0, 0
   lw      ra, 12(sp)
   addi    sp, sp, 16
   ret
