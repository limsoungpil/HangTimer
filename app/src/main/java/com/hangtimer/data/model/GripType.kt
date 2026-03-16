package com.hangtimer.data.model

enum class GripType(val displayName: String, val description: String) {
    HALF_CRIMP("하프 크림프", "손가락 90도로 구부린 자세"),
    FULL_CRIMP("풀 크림프", "엄지로 검지를 감싸는 자세"),
    OPEN_HAND("오픈 핸드", "손가락을 자연스럽게 편 자세"),
    THREE_FINGER_DRAG("3핑거 드래그", "검지, 중지, 약지 사용"),
    TWO_FINGER_IM("2핑거 (검지+중지)", "검지와 중지만 사용"),
    TWO_FINGER_MR("2핑거 (중지+약지)", "중지와 약지만 사용"),
    WIDE_PINCH("와이드 핀치", "넓은 핀치 그립"),
    NARROW_PINCH("내로우 핀치", "좁은 핀치 그립"),
    SLOPER("슬로퍼", "경사면 홀드"),
    JUG("저그", "큰 홀드"),
    CUSTOM("커스텀", "사용자 정의 그립")
}
