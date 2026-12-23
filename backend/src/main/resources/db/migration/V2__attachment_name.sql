-- The name that the sender gave the file. The path no longer contains it.
alter table chat_message add column attachment_name text;

update chat_message set attachment_name = regexp_replace(chat_attachment, '^.*/', '') where chat_attachment <> '';
