UPDATE work_requests SET
    title = '商品画像の編集',
    project_name = '商品画像の編集',
    description = '商品画像の明るさ・トリミング・色調を調整し、販売用画像を制作します。',
    work_content = '商品画像の編集',
    remarks = '納品前に内容をご確認ください。',
    note = '納品前に内容をご確認ください。',
    department = '営業部',
    business_division_name = '営業部',
    department_contact_person = '佐藤 花子'
WHERE id = 4;

UPDATE work_requests SET
    title = 'Webサイトのデザイン修正',
    project_name = 'Webサイトのデザイン修正',
    description = 'Webサイトのレイアウトを修正し、レスポンシブ表示と操作性を改善します。',
    work_content = 'Webサイトのデザイン修正',
    remarks = '修正内容を確認後、再提出してください。',
    note = '修正内容を確認後、再提出してください。',
    department = '開発部',
    business_division_name = '開発部',
    department_contact_person = '佐藤 花子'
WHERE id = 5;

UPDATE work_requests SET
    title = 'バナー画像の制作',
    project_name = 'バナー画像の制作',
    description = 'キャンペーン用バナー画像を指定サイズで制作し、配信素材を確認します。',
    work_content = 'バナー画像の制作',
    remarks = '納品前に内容をご確認ください。',
    note = '納品前に内容をご確認ください。',
    department = 'デザイン部',
    business_division_name = 'デザイン部',
    department_contact_person = '佐藤 花子'
WHERE id = 6;

UPDATE work_requests SET
    title = 'データ入力および確認',
    project_name = 'データ入力および確認',
    description = '入力データの登録、重複確認、表記ゆれの修正を行います。',
    work_content = 'データ入力および確認',
    remarks = '確認結果を記録してください。',
    note = '確認結果を記録してください。',
    department = '管理部',
    business_division_name = '管理部',
    department_contact_person = '佐藤 花子'
WHERE id = 7;

UPDATE work_requests SET
    title = 'カタログデータの確認',
    project_name = 'カタログデータの確認',
    description = 'カタログ掲載データの日時・数量・表記を確認し、修正箇所を整理します。',
    work_content = 'カタログデータの確認',
    remarks = '納期前に最終確認を行ってください。',
    note = '納期前に最終確認を行ってください。',
    department = '管理部',
    business_division_name = '管理部',
    department_contact_person = '佐藤 花子'
WHERE id = 8;

UPDATE work_requests SET
    title = '製品画像のレタッチ',
    project_name = '製品画像のレタッチ',
    description = '製品画像の背景調整、色補正、仕上げを行い、数量分の納品素材を制作します。',
    work_content = '製品画像のレタッチ',
    remarks = '納品形式と数量を確認してください。',
    note = '納品形式と数量を確認してください。',
    department = 'デザイン部',
    business_division_name = 'デザイン部',
    department_contact_person = '佐藤 花子'
WHERE id = 9;

UPDATE work_request_history SET assignee_name = '佐藤 花子'
WHERE assignee_name = 'Nguyễn Minh Anh';
UPDATE work_request_history SET assignee_name = '田中 太郎'
WHERE assignee_name = 'Quản trị viên ATA';
UPDATE work_request_history SET assignee_name = '山田 翔'
WHERE assignee_name = 'Lê Quang Huy';
UPDATE work_request_history SET assignee_name = '高橋 美咲'
WHERE assignee_name = 'Trần Nhật Linh';

UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'xử lý tiếp', '処理を継続');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Test cập nhật giữ mã', 'バナー画像の制作');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Test tự động sinh mã', 'バナー画像の制作');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Kiểm tra cập nhật không tạo mới', 'キャンペーン用バナーを更新');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Kiểm tra tạo mới', 'キャンペーン用バナーを新規制作');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Test datetime updated', 'カタログデータの確認');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Test datetime', 'カタログデータの確認');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Du an B', 'Webサイトのデザイン修正');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Test quantity', '製品画像のレタッチ');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'quantity test', '製品画像の数量を確認');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'AB', 'データ入力および確認');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'xử lý tiếp', '処理を継続');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Lê Quang Huy', '山田 翔');
UPDATE work_request_history SET changed_fields = REPLACE(changed_fields, 'Trần Nhật Linh', '高橋 美咲');

UPDATE work_request_events SET payload = REPLACE(payload, 'Nguyễn Minh Anh', '佐藤 花子');
UPDATE work_request_events SET payload = REPLACE(payload, 'Quản trị viên ATA', '田中 太郎');
UPDATE work_request_events SET payload = REPLACE(payload, 'Lê Quang Huy', '山田 翔');
UPDATE work_request_events SET payload = REPLACE(payload, 'Trần Nhật Linh', '高橋 美咲');
UPDATE work_request_events SET payload = REPLACE(payload, 'Du an B', 'Webサイトのデザイン修正');
UPDATE work_request_events SET payload = REPLACE(payload, 'Test cập nhật giữ mã', 'バナー画像の制作');
UPDATE work_request_events SET payload = REPLACE(payload, 'Test tự động sinh mã', 'バナー画像の制作');
UPDATE work_request_events SET payload = REPLACE(payload, 'Test datetime updated', 'カタログデータの確認');
UPDATE work_request_events SET payload = REPLACE(payload, 'Test quantity', '製品画像のレタッチ');

UPDATE notifications n
JOIN work_requests wr ON wr.id = n.work_request_id
SET n.title = CASE n.notification_type
        WHEN 'NEW_REQUEST' THEN '新しい作業依頼'
        WHEN 'STATUS_CHANGED' THEN '作業依頼のステータスが変更されました'
        WHEN 'NEW_REVISION' THEN '顧客が依頼を修正しました'
        WHEN 'DELIVERABLE_RECORDED' THEN '成果物が登録されました'
        WHEN 'HOURS_CONFIRMED' THEN '作業時間が確定しました'
        WHEN 'HOURS_ADJUSTED' THEN '作業時間が調整されました'
        WHEN 'COMMENTED' THEN '新しいコメントがあります'
        ELSE '通知'
    END,
    n.message = CASE n.notification_type
        WHEN 'NEW_REQUEST' THEN CONCAT('作業依頼「', wr.title, '」が登録されました。')
        WHEN 'STATUS_CHANGED' THEN CONCAT('作業依頼「', wr.title, '」のステータスが変更されました。')
        WHEN 'NEW_REVISION' THEN CONCAT('作業依頼「', wr.title, '」が修正されました。')
        WHEN 'DELIVERABLE_RECORDED' THEN CONCAT('作業依頼「', wr.title, '」に成果物が登録されました。')
        WHEN 'HOURS_CONFIRMED' THEN CONCAT('作業依頼「', wr.title, '」の作業時間が確定しました。')
        WHEN 'HOURS_ADJUSTED' THEN CONCAT('作業依頼「', wr.title, '」の作業時間が調整されました。')
        WHEN 'COMMENTED' THEN CONCAT('作業依頼「', wr.title, '」に新しいコメントがあります。')
        ELSE '新しい通知があります。'
    END;

UPDATE work_status_history SET comment = 'ステータスを更新しました'
WHERE comment IS NOT NULL
  AND comment NOT LIKE '%会社%'
  AND comment NOT LIKE '%制作%'
  AND comment NOT LIKE '%顧客%';

UPDATE work_request_revisions SET comment = '依頼内容を更新しました'
WHERE comment IS NOT NULL;
