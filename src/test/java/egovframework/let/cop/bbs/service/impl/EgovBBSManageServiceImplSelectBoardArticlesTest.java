package egovframework.let.cop.bbs.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;

import org.egovframe.rte.fdl.crypto.EgovCryptoService;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import egovframework.com.cmm.service.EgovFileMngService;
import egovframework.let.cop.bbs.domain.model.BoardVO;
import egovframework.let.cop.bbs.domain.repository.BBSManageDAO;
import egovframework.let.cop.bbs.dto.request.BbsSearchRequestDTO;
import egovframework.let.cop.bbs.dto.response.BbsManageListResponseDTO;
import egovframework.let.utl.fcc.service.EgovDateUtil;

/**
 * @Class             EgovBBSManageServiceImplSelectBoardArticlesTest.java
 * @Description     시작일/종료일 중 하나만 값이 있는 게시물이 있으면 {@link EgovDateUtil#getDaysDiff}가
 *                        빈 문자열에 대해 IllegalArgumentException을 던져 목록 조회 전체가 실패하던
 *                        selectBoardArticles()의 유효게시판(BBSA01) 만료 판정 버그 회귀 테스트
 * @author            content_j
 * @since             2026. 8. 27.
 *
 * <pre>
 * <개정이력(Modification Information)>
 * 개정일자                 개정자                  개정내용
 * ------------------ ----------- --------------------------
 * 2026. 8. 27.          content_j         최초생성
 *
 * </pre>
 */
@ExtendWith(MockitoExtension.class)
class EgovBBSManageServiceImplSelectBoardArticlesTest {

	@Mock
	private BBSManageDAO bbsMngDAO;

	@Mock
	private EgovFileMngService fileService;

	@Mock
	private EgovCryptoService cryptoService;

	@Mock
	private EgovIdGnrService egovNttIdGnrService;

	@InjectMocks
	private EgovBBSManageServiceImpl egovBBSManageService;

	@Test
	@DisplayName("시작일만 있고 종료일이 빈 게시물도 예외 없이 조회되며, 시작일 기준으로만 만료 여부가 판단된다")
	void selectBoardArticles_onlyBeginDate_doesNotThrowAndEvaluatesExpiryByBeginDateOnly() throws Exception {
		// given: 시작일은 과거(이미 시작됨), 종료일은 빈 문자열("종료일 없음" 상시 게시글)
		BoardVO vo = new BoardVO();
		vo.setNtceBgnde("20200101");

		when(bbsMngDAO.selectBoardArticleList(any())).thenReturn(List.of(vo));
		when(bbsMngDAO.selectBoardArticleListCnt(any())).thenReturn(1);

		BbsSearchRequestDTO searchVO = new BbsSearchRequestDTO();
		PaginationInfo paginationInfo = new PaginationInfo();

		// when & then: getDaysDiff("")로 인한 IllegalArgumentException 없이 정상 조회되어야 한다
		BbsManageListResponseDTO result = assertDoesNotThrow(
				() -> egovBBSManageService.selectBoardArticles(searchVO, paginationInfo, "BBSA01"));

		System.out.println("======================================");
		System.out.println("ntceBgnde  = " + vo.getNtceBgnde());
		System.out.println("ntceEndde  = " + vo.getNtceEndde());
		System.out.println("isExpired  = " + vo.getIsExpired());
		System.out.println("resultList.size() = " + result.getResultList().size());
		System.out.println("======================================");

		assertEquals(1, result.getResultList().size());
		// 시작일이 이미 지났으므로(오늘보다 과거) 시작일만으로는 만료 처리되지 않는다
		assertEquals("N", vo.getIsExpired());
	}

	@Test
	@DisplayName("종료일만 있고 시작일이 빈 게시물도 예외 없이 조회되며, 종료일 기준으로 만료 여부가 판단된다")
	void selectBoardArticles_onlyEndDate_doesNotThrowAndEvaluatesExpiryByEndDateOnly() throws Exception {
		// given: 종료일은 과거(이미 종료됨), 시작일은 빈 문자열
		BoardVO vo = new BoardVO();
		vo.setNtceEndde("20200101");

		when(bbsMngDAO.selectBoardArticleList(any())).thenReturn(List.of(vo));
		when(bbsMngDAO.selectBoardArticleListCnt(any())).thenReturn(1);

		BbsSearchRequestDTO searchVO = new BbsSearchRequestDTO();
		PaginationInfo paginationInfo = new PaginationInfo();

		// when & then
		BbsManageListResponseDTO result = assertDoesNotThrow(
				() -> egovBBSManageService.selectBoardArticles(searchVO, paginationInfo, "BBSA01"));

		System.out.println("======================================");
		System.out.println("ntceBgnde  = " + vo.getNtceBgnde());
		System.out.println("ntceEndde  = " + vo.getNtceEndde());
		System.out.println("isExpired  = " + vo.getIsExpired());
		System.out.println("resultList.size() = " + result.getResultList().size());
		System.out.println("======================================");

		assertEquals(1, result.getResultList().size());
		// 종료일이 오늘보다 과거이므로 만료 처리되어야 한다
		assertEquals("Y", vo.getIsExpired());
	}
}
