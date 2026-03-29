package org.ming.mwiter.api.common.util.ai

import org.ming.mwiter.api.common.util.DateUtil

enum class ProptCont(
    private val model: String,
    private val generator: (String) -> String) {
    GEMININI_EMBEDED(
        model = "gemini-embedding-2-preview:embedContent",
        generator = { content ->
        """
            $content
        """.trimMargin()
        }),

    GEMININI_DAILY_KEYWORD(
        model = "gemini-3-flash-preview",
        generator = { content ->
            """
                ### Role: 실시간 뉴스 큐레이터
                ### Task: Google Search를 통해 오늘(${DateUtil.today()})의 대한민국 및 글로벌 핵심 이슈를 분석하고 카테고리별 키워드 추출
                
                ### 태그 리스트:
                [${content}]
                
                ### 지시 사항 (Search Instructions):
                1. 반드시 Google Search를 사용하여 오늘(${DateUtil.today()}) 발행된 최신 뉴스 기사들을 검색할 것.
                2. 한국의 주요 일간지, 테크 전문지, 경제지의 헤드라인을 우선적으로 참고할 것.
                3. 모델 내부의 학습 데이터(과거 지식)는 완전히 무시하고, 오직 실시간 검색 결과에만 기반하여 답변할 것.
                4. 경제의 경우 글로벌 이슈를 2가지를 꼭 포함할 것. 
                
                ### 제약 사항 (Constraints):
                1. 각 태그별로 가장 언급량이 많은 핵심 키워드 5개를 선정할 것.
                2. 결과는 반드시 마크다운(```json) 없이 **순수 JSON Array** 형식으로만 응답할 것. 다른 설명은 절대 생략할 것.
                
                ### 응답 형식 (JSON Array):
                [
                  {
                    "tag": "태그 ID",
                    "keyword": ["핵심", "키워드", "5개"]
                  }
                ]
            """.trimIndent()
        }),
    OLLAMA_INIT(
        model = "llama3.1",
        generator = { content ->
            """
            ### 태그 리스트:
            [TECH, ECONOMY, POLITICS, SOCIETY, LIFESTYLE, CAREER, CULTURE, SPORTS]
            ### 본문:
            내용: $content

            ### 요구사항:
            1. 위 본문을 분석하여 가장 적합한 태그 하나를 선정할 것.
            2. 결과는 반드시 아래 JSON 형식으로만 응답할 것. 다른 설명은 생략할 것.

            ### 응답 형식:
            {
              "tag": "선정된 태그 ID",
              "keyword": ["핵심", "키워드", "3개"]
              "body":  "본문 내용을 세 줄로 요약(200자 이내, 호기심 자극)"
            }
            """.trimIndent()
        });

    fun generate(content: String): PromptDto {
        return PromptDto(
            model = model,
            prompt = generator(content)
        )
    }
}