.text
.globl encrypt_data
encrypt_data:
    addi    sp, sp, -16
    sw      ra, 12(sp)

    li      t0, 1
    blt     a1, t0, ENC_FAIL
    li      t0, 26
    bgt     a1, t0, ENC_FAIL
ENC_LOOP:
    lbu     t1, 0(a0)
    beqz    t1, ENC_FINISH_SUCCES

    li      t2, 'A'
    blt     t1, t2, ENC_FAIL_CHAR
    li      t3, 'Z'
    bgt     t1, t3, ENC_FAIL_CHAR

    addi    t1, t1, -65
    add     t1, t1, a1

    li      t4, 26

ENC_NORM_LOOP:
    blt     t1, t4, ENC_NORM_DONE
    addi    t1, t1, -26
    j       ENC_NORM_LOOP

ENC_NORM_DONE:

    addi    t1, t1, 65
    sb      t1, 0(a2)

    addi    a0, a0, 1
    addi    a2, a2, 1
    j       ENC_LOOP

ENC_FINISH_SUCCESS:

    sb      zero, 0(a2)
    li      a0, 1
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret

ENC_FAIL_CHAR:
ENC_FAIL:

    sb      zero, 0(a2)
    li      a0, 0
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret

