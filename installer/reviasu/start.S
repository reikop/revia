// REVIA © 2026 reikop — https://github.com/reikop/revia
// PolyForm Strict License 1.0.0 and ADDITIONAL_PERMISSION.md: see LICENSE / ADDITIONAL_PERMISSION.md.
	.syntax unified
	.arm
	.section .text.start,"ax",%progbits
	.global _start
	.type _start,%function
_start:
	ldr r0, [sp]
	add r1, sp, #4
	add r2, r1, r0, lsl #2
	add r2, r2, #4
	bl c_main
	mov r7, #1
	svc #0
	.size _start, .-_start
