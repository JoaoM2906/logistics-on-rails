    .text
    .globl dequeue_value

dequeue_value:
    addi    sp, sp, -16
    sw      ra, 12(sp)

    lw      t0, 0(a2)
    beqz    t0, RETURN_ZERO

    lw      t1, 0(a3)
    slli    t2, t1, 2
    add     t3, a0, t2
    lw      t4, 0(t3)
    sw      t4, 0(a5)

    addi    t1, t1, 1
    bne     t1, a1, DT1
    li      t1, 0
DT1:
    sw      t1, 0(a3)

    addi    t0, t0, -1
    sw      t0, 0(a2)

    li      a0, 1
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret

RETURN_ZERO:
    li      a0, 0
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret
