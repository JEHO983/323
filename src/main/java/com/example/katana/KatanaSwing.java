package com.example.katana;

/**
 * 평타 1타(우상단 -> 좌하단 사선 베기)의 키프레임 데이터.
 * 진행도 p(0~1)는 스윙 12틱 전체를 뜻한다. 12틱 = 0.6초.
 *
 * 구간: 0~0.17 예비동작(준비) / 0.17~0.38 베기(가속) / 0.38~0.62 잔심(감속) / 0.62~1.0 복귀
 *
 * 열 순서 (각도는 도 단위, 이동은 블록 단위):
 *   3인칭: 팔 pitch, 팔 yaw, 팔 roll, 몸통 yaw
 *   1인칭: 위치 x, y, z, 회전 X, Y, Z
 * 모든 값은 오른손잡이 기준이고, 왼손잡이는 좌우 부호를 자동으로 뒤집는다.
 */
public final class KatanaSwing {
	public static final int SWING_TICKS = 12;

	public static final int ARM_PITCH = 0, ARM_YAW = 1, ARM_ROLL = 2, BODY_YAW = 3;
	public static final int FP_X = 4, FP_Y = 5, FP_Z = 6, FP_RX = 7, FP_RY = 8, FP_RZ = 9;
	public static final int N = 10;

	private static final float[] TIMES = {0.00f, 0.17f, 0.38f, 0.62f, 1.00f};

	private static final float[][] KEYS = {
		//  armP   armY   armR  bodyY |  x      y      z   |  rx    ry    rz
		{   -18,     0,     0,     0,    0.00f, 0.00f, 0.00f,    0,    0,    0 },  // 대기
		{  -125,   -26,    14,   -22,    0.06f, 0.32f, 0.05f,   30,    0,  -28 },  // 예비동작: 칼을 오른쪽 위 뒤로
		{   -46,    38,    -6,    26,   -0.40f,-0.12f,-0.30f,  -55,    0,   40 },  // 베기 최고점: 몸통 회전, 칼이 몸 앞을 가로지름
		{   -26,    54,   -11,    34,   -0.52f,-0.30f,-0.22f,  -42,   12,   58 },  // 잔심: 왼쪽 아래로 흘러감
		{   -18,     0,     0,     0,    0.00f, 0.00f, 0.00f,    0,    0,    0 },  // 복귀
	};

	// 구간별 이징. 0=ease-out(서서히 멈춤) 1=ease-in(강한 가속) 2=ease-out 3=ease-in-out
	private static final int[] EASE = {0, 1, 0, 3};

	private static final float[][] K = new float[KEYS.length][N];

	static {
		for (int i = 0; i < KEYS.length; i++) {
			for (int c = 0; c < N; c++) {
				boolean angle = c <= BODY_YAW || c >= FP_RX;
				K[i][c] = angle ? (float) Math.toRadians(KEYS[i][c]) : KEYS[i][c];
			}
		}
	}

	/** 진행도 p에 해당하는 포즈를 out 배열에 채운다. 각도는 라디안. */
	public static void sample(float p, float[] out) {
		p = Math.max(0f, Math.min(1f, p));
		int seg = 0;
		while (seg < TIMES.length - 2 && p > TIMES[seg + 1]) seg++;
		float t = (p - TIMES[seg]) / (TIMES[seg + 1] - TIMES[seg]);
		float e = ease(EASE[seg], t);
		for (int c = 0; c < N; c++) {
			out[c] = K[seg][c] + (K[seg + 1][c] - K[seg][c]) * e;
		}
	}

	private static float ease(int type, float t) {
		return switch (type) {
			case 0, 2 -> 1f - (float) Math.pow(1f - t, 3);          // ease-out cubic
			case 1 -> (float) Math.pow(t, 2.2);                      // ease-in: 끝에서 가장 빠름
			default -> 0.5f - 0.5f * (float) Math.cos(Math.PI * t);  // ease-in-out sine
		};
	}

	private KatanaSwing() {}
}
