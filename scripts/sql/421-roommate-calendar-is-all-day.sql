-- PostgreSQL. 기존 버전의 일정 쓰기를 중단한 뒤 새 버전 기동 전에 실행한다.
BEGIN;

ALTER TABLE roommate_calendar ADD COLUMN is_all_day boolean;

-- 기존 일정은 시작과 종료가 같은 경우에만 하루 종일로 표시했다.
UPDATE roommate_calendar SET is_all_day = (start_date = end_date);

ALTER TABLE roommate_calendar ALTER COLUMN is_all_day SET NOT NULL;

COMMIT;
