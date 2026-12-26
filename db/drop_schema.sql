-- Deletes every exam portal table and sequence, including all data in them.
BEGIN
  FOR t IN (SELECT table_name FROM user_tables WHERE table_name IN (
    'ADMINS','TEACHER','STUDENT','EXAM','EXAM_QUESTION','STUDENT_EXAM','RESULT'
  )) LOOP
    EXECUTE IMMEDIATE 'DROP TABLE ' || t.table_name || ' CASCADE CONSTRAINTS';
  END LOOP;

  FOR s IN (SELECT sequence_name FROM user_sequences WHERE sequence_name IN (
    'ADMIN_SEQ','TEACHER_SEQ','STUDENT_SEQ','EXAM_SEQ','EXAM_Q_SEQ','STUDENT_EXAM_SEQ','RESULT_SEQ'
  )) LOOP
    EXECUTE IMMEDIATE 'DROP SEQUENCE ' || s.sequence_name;
  END LOOP;
END;
/
